# 依存ルールと契約

種別: rules

モジュール境界、命名、DI スコープ、`:core:data` の契約と現行の制約を定めます。モジュール構成とパッケージ一覧は [アーキテクチャ](./architecture.md) を参照してください。

## 規則と強制手段

| ID | 規則 | 強制手段 |
| --- | --- | --- |
| R1 | 依存は内向きのみ（`model` ← `domain` ← `data` / `feature` ← `app`、および `designsystem` はプロジェクト依存を持たない） | 循環依存のみ Gradle、それ以外はレビュー |
| R2 | `:feature:*` から `:core:data` および他の `:feature:*` への依存禁止 | レビュー |
| R3 | `:core:model` と `:core:domain` の Android・Room・Gson 依存禁止 | Android の型は JVM モジュール（コンパイルエラー）、Gson・Room 依存はレビュー |
| R4 | `:core:domain` の公開シグネチャに出る自作の型は `:core:model` か `:core:domain` に配置 | Gradle の依存方向（コンパイルエラー） |
| R5 | `:core:data` 専用の型（DTO、変換、DataSource、Repository 実装）は `internal` | Kotlin `internal`＋レビュー |
| R6 | ViewModel は Repository インターフェースと UseCase のみを注入 | `:core:data` の `internal`＋レビュー |
| R7 | 画面遷移は callback で行い、`NavHostController` と route を `:app` の外で参照しない | `:app` の route 定数はコンパイルエラー、`NavHostController` はレビュー |
| R8 | 素通しの UseCase を作らない。純粋な計算はモデル側の関数に置く | レビュー |

## 禁止例と理由

### R2: feature から data / 他 feature への依存

```kotlin
// feature/<feature>/build.gradle.kts
dependencies {
    implementation(projects.core.data)       // 禁止: 具象への依存
    implementation(projects.feature.setting) // 禁止: feature 同士の依存
}
```

理由: feature が data の具象を知ると依存性逆転が崩れます。設定タブのように画面を埋め込む場合は、`:app` の `Navigation.kt` が slot（`@Composable` ラムダ）で渡します。

### R3: model / domain へのフレームワーク混入

```kotlin
// :core:model
import com.google.gson.annotations.SerializedName // 禁止: 永続化の都合を持ち込む
```

理由: `:core:model` と `:core:domain` の本番コードで許可する外部依存は Kotlin 標準ライブラリ、`kotlinx-coroutines-core`（`:core:domain` のみ）、`javax.inject`（`:core:domain` のみ）、`hilt-core`（`:core:domain` のみ。`nitech-hilt` が KSP の `hilt-android-compiler` とともに追加）です。

### R5: data 実装の公開

```kotlin
// :core:data
class RoomRepositoryImpl @Inject constructor(/* ... */) : RoomRepository // 禁止: public 化
```

理由: 外部へ公開する型は `RepositoryModule` のみです。`RepositoryModule` は Dagger 生成コードの都合で `public`（`@Binds` メソッドは `internal`）にしています。

### R6 / R7: ViewModel と Composable の外側依存

```kotlin
@HiltViewModel
class SampleViewModel @Inject constructor(
    private val context: Context,           // 禁止: Android 依存
    private val repo: RoomRepositoryImpl,   // 禁止: 具象注入
) : ViewModel()

@Composable
fun SampleScreen(navController: NavHostController) { /* 禁止: route / controller 参照 */ }
```

理由: ViewModel と画面はインターフェース、UseCase、遷移 callback だけで構成します。`NavHostController` は `hilt-navigation-compose` 経由で feature から推移的に参照できるため、レビューで排除します。

### R8: UseCase の作成基準

必須: 次のいずれかを満たす手順だけを UseCase にします。

1. 複数の Repository や副作用を順序立てて呼ぶ（例: `InitializeRoomsDataUseCase`）。
2. 複数の ViewModel から再利用する。
3. ViewModel から切り出すとロジックが明確に簡潔になる。

自分のモデルデータだけで決まる計算（空き判定など）は `:core:model` の `VacancyRules.kt` に置きます。

## 命名と配置の規則

- 禁止: 業務モデルに `DataModel` の接尾辞を付けること（正しい例: `LectureRoom`、`RoomEvent`、`DailySchedule`、`VacancyStatus`）。
- 必須: `:core:data` の `<機能>.model` に、DTO・Entity・DAO・Database と DataSource の入出力に使う値型を置く。mapper は機能のパッケージ直下に置く。
- 必須: Entity / JSON / API 応答の型の接尾辞は `*Entity`（Room）、`*Json`（JSON）、`*Response`（API 応答）にする。
- 必須: Repository のインターフェースは `*Repository`、実装は `*RepositoryImpl` とする。
- 必須: UseCase は `<Verb><Noun>UseCase` とし、`operator fun invoke` を持つ。

## DI スコープ

必須: `@Singleton` は、状態を持つクラスとリソース提供だけに付けます。付与対象は次のとおりです。

| 対象 | 種別 | 理由 |
| --- | --- | --- |
| `AuthSession` | クラス | セッション状態の保持 |
| `RoomRepositoryImpl` | クラス | デモモード等の状態保持 |
| `RoomLocalDataSource` | クラス | ローカル取得状態の保持 |
| `UserCredentialsLocalDataSource` | クラス | Tink `Aead` のキャッシュと鍵リセット |
| `DataModule.provideCredentialsDataStore` | `@Provides` | `credentials.preferences_pb` の単一インスタンス |
| `DataModule.provideSettingsDataStore` | `@Provides` | `settings.preferences_pb` の単一インスタンス |
| `DataModule.provideNITechAuthService` | `@Provides` | Retrofit / OkHttp クライアントの共有 |

## `:core:data` の契約

- 必須（認証情報とバックアップ）: 認証情報は Tink で暗号化し、鍵は Android Keystore のマスターキーで保護します。復号鍵だけが失われた場合、`UserCredentialsLocalDataSource` は keyset を破棄して `null` を返し再サインインへ戻します。`app/src/main/res/xml/backup_rules.xml` と `data_extraction_rules.xml` の 3 パス（`credentials_preference.xml`、`credentials_preference.xml.bak`、`datastore/credentials.preferences_pb`）をバックアップ・端末移行の対象外に保ちます。
- 必須（WebView 取得）: `CampusSquareWebFetcher` はウィンドウに載せない WebView を `ApplicationContext` で駆動します。ウィンドウ外の `View.post` は実行されないため、メインスレッド投入には `Handler(Looper.getMainLooper())` を使います。
- 制約（HTML 解析）: `CampusSquareHtmlParser` は学内システム（CampusSquare）の HTML 構造に依存します。学内側の変更で取得・解析が壊れ得ます。
- 必須（Room スキーマ変更）: 通常 DB（`lecture_room`）とデモ用アセット DB（`lecture_room.db`）の 2 つの `databaseBuilder` が同じ `LectureRoomDatabase` を使います。スキーマ変更時は、`version` を上げる、`Migration` を両方の builder に追加する、`core/data/schemas/` の新 JSON をコミットする、`core/data/src/main/assets/lecture_room.db` を新スキーマで作り直す、の 4 点をすべて行います。
- 必須（建物の追加）: `core/data/src/main/res/raw/buildings.json` に建物を追加するときは、`BuildingDisplayTable.kt` と `:feature:main` の文字列・画像リソースを同時に更新します。表示テーブルに ID がないと `BuildingVacancyScreen` の `mapNotNull` でエラーを出さずに画面から省かれます。

## 現行の制約

- 必須（遷移引数の keep ルール）: `app/src/main/java/com/punyo/nitechvacancyviewer/ui/navigation/Navigation.kt` は `LectureRoom` と `Array<LectureRoom>` を `NavGson` で JSON 文字列にして遷移引数へ渡します。遷移引数の型は `com.punyo.nitechvacancyviewer.core.model` に置き、`app/proguard-rules.pro` の `-keep class com.punyo.nitechvacancyviewer.core.model.** { *; }` を保ちます。型の移動や keep ルールの変更時は、R8 が有効な `staging` ビルドで画面遷移を確認します。`:core:data` のリフレクション対象は `core/data/consumer-rules.pro` の `-keep class com.punyo.nitechvacancyviewer.core.data.*.model.** { *; }` で保持します。
- 制約（遷移引数の URI エンコード）: `Navigation.kt` の `roomVacancyScreenRoute` と `reservationTableScreenRoute` は JSON 文字列を `replace` で route に直接埋め込んでいます。フィールドに `/` が含まれると route が一致せず遷移に失敗し得ます。
- 必須（`protobuf-java` 固定）: ルートの `build.gradle.kts` の `buildscript` で `com.google.protobuf:protobuf-java` の版を固定しています（`oss-licenses-plugin` が引き上げる版と AGP の Tink との衝突警告を避けるため）。AGP 更新時に固定の要否を見直します。

## 静的検査の範囲

ktlint はコードスタイルのみ検査します。R1（循環依存以外）、R2、R3（Gson・Room 依存）、R5（`internal` 化の妥当性）、R6、R7（`NavHostController` 参照）、R8、keep ルール整合は機械検査を持たないため、レビューで確認します。

Related: [ドキュメント索引](./index.md) · [アーキテクチャ](./architecture.md) · [画面と feature の追加手順](./building-a-feature.md) · [開発環境とリリース](./development.md)
