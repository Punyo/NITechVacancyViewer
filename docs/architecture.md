# アーキテクチャ

種別: map

NITechVacancyViewer のモジュール構成、依存グラフ、`build-logic` の convention plugin、パッケージ構成を説明します。依存ルールの規範と禁止例は [依存ルールと契約](./enforcement.md) を参照してください。

## 設計方針

小規模なアプリであり、ビルド時間の短縮ではなく、Clean Architecture の学習と依存方向のビルド時強制を目的に 8 モジュールへ分割しています。

## モジュール構成

各モジュールは責務ごとに分け、`:core:model` と `:core:domain` は JVM モジュールとしています。

| モジュール | 種別 | 主な責務 |
| --- | --- | --- |
| `:app` | Android application | アプリの起動点、画面遷移の接続、ビルドタイプと署名、`oss-licenses` プラグイン |
| `:core:model` | JVM library | 業務モデルと、モデルだけで完結する空き判定ルール |
| `:core:domain` | JVM library | Repository インターフェース、ドメイン結果型、複数 Repository を束ねる UseCase |
| `:core:data` | Android library | Repository 実装、DataSource、ローカル保存、暗号化、認証通信、WebView 取得、HTML 解析、Hilt モジュール、同梱アセット |
| `:core:designsystem` | Android library | Material 3 テーマと共通 UI コンポーネント |
| `:feature:startup` | Android library | 初期化とサインインの画面フロー |
| `:feature:main` | Android library | メイン画面、建物別空室一覧、教室一覧、予約詳細表 |
| `:feature:setting` | Android library | 設定画面とライセンス画面への導線 |

## 依存グラフ

```mermaid
flowchart TD
    app[":app"]
    startup[":feature:startup"]
    main[":feature:main"]
    setting[":feature:setting"]
    data[":core:data"]
    designsystem[":core:designsystem"]
    domain[":core:domain"]
    model[":core:model"]

    app --> startup
    app --> main
    app --> setting
    app --> data
    app --> designsystem
    app --> domain
    app --> model

    startup --> domain
    startup --> model
    startup --> designsystem
    main --> domain
    main --> model
    main --> designsystem
    setting --> domain
    setting --> model
    setting --> designsystem

    data --> domain
    data --> model
    domain --> model

    classDef appLayer fill:#ede9fe,stroke:#6d28d9,color:#1e1b4b
    classDef featureLayer fill:#dbeafe,stroke:#1d4ed8,color:#172554
    classDef coreImplLayer fill:#dcfce7,stroke:#15803d,color:#14532d
    classDef coreInnerLayer fill:#fef3c7,stroke:#b45309,color:#451a03

    class app appLayer
    class startup,main,setting featureLayer
    class data,designsystem coreImplLayer
    class domain,model coreInnerLayer
```

色は層を示します。紫はアプリ組み立て、青は feature、緑は Android 依存の core、黄は純 JVM の core です。

`:core:domain` は公開シグネチャに `:core:model` の型を含むため `api(projects.core.model)` で公開します。その他のモジュール間依存は `implementation` です。`:core:designsystem` は他のプロジェクトモジュールに依存しません。

## Clean Architecture との対応

| 層 | 要素 | モジュール |
| --- | --- | --- |
| Entities | 業務モデルと純粋な業務ルール | `:core:model` |
| Use Cases | Repository インターフェース、結果型、UseCase | `:core:domain` |
| Interface Adapters: Controller / Presenter | ViewModel、UiState 変換 | `:feature:*` |
| Interface Adapters: Gateway | Repository 実装、DataSource、DTO、変換、WebView 取得、HTML 解析 | `:core:data` |
| 組み立て（外周） | `@HiltAndroidApp` による DI の起点、`NavHost` による画面遷移の接続、`Activity` | `:app` |

## Convention plugin（`build-logic`）

ビルド設定は `build-logic/convention` の binary plugin に集約しています。全プラグインの ID は `com.punyo.nitechvacancyviewer.` で始まり、`gradle/libs.versions.toml` のエイリアスから適用します。SDK や Java 互換の値は `build-logic/convention/src/main/kotlin/com/punyo/nitechvacancyviewer/buildlogic/KotlinAndroid.kt` と `app/build.gradle.kts` を参照してください。

| エイリアス | プラグイン ID | 主な適用内容 |
| --- | --- | --- |
| `nitech-android-application` | `com.punyo.nitechvacancyviewer.android.application` | `com.android.application`、ktlint、Compose、Android 共通設定 |
| `nitech-android-library` | `com.punyo.nitechvacancyviewer.android.library` | `com.android.library`、ktlint、Android 共通設定 |
| `nitech-android-library-compose` | `com.punyo.nitechvacancyviewer.android.library.compose` | Compose コンパイラプラグインと Compose 依存 |
| `nitech-android-feature` | `com.punyo.nitechvacancyviewer.android.feature` | `android.library`、`android.library.compose`、`hilt`、`lifecycle-*`、`hilt-navigation-compose` |
| `nitech-android-room` | `com.punyo.nitechvacancyviewer.android.room` | `androidx.room`、KSP、`room.generateKotlin=true`、`schemaDirectory`、Room 依存 |
| `nitech-hilt` | `com.punyo.nitechvacancyviewer.hilt` | KSP。Android では `hilt-android`、JVM では `hilt-core` |
| `nitech-jvm-library` | `com.punyo.nitechvacancyviewer.jvm.library` | `org.jetbrains.kotlin.jvm`、ktlint、JVM 共通設定 |

ルートと `build-logic` の `gradle.properties` で `parallel`、`caching`、`configuration-cache` を有効にし、`settings.gradle.kts` で `TYPESAFE_PROJECT_ACCESSORS` を有効にしています。AGP の built-in Kotlin を使うため、`kotlin-android` は適用しません。

## パッケージと namespace

Android モジュールの `namespace` は、そのモジュールのルートパッケージと一致しています。`:core:model` と `:core:domain` は JVM モジュールのため `namespace` を持ちません。

| モジュール | ルートパッケージ | サブパッケージ |
| --- | --- | --- |
| `:app` | `com.punyo.nitechvacancyviewer` | `application`、`ui.navigation` |
| `:core:model` | `com.punyo.nitechvacancyviewer.core.model` | なし |
| `:core:domain` | `com.punyo.nitechvacancyviewer.core.domain` | なし |
| `:core:data` | `com.punyo.nitechvacancyviewer.core.data` | `auth`（`model`）、`building`（`model`）、`room`（`model`）、`setting`、`di` |
| `:core:designsystem` | `com.punyo.nitechvacancyviewer.core.designsystem` | `theme`、`component` |
| `:feature:startup` | `com.punyo.nitechvacancyviewer.feature.startup` | `initialize`、`signin` |
| `:feature:main` | `com.punyo.nitechvacancyviewer.feature.main` | `buildingvacancy`、`roomvacancy`、`roomreservation`（メイン画面は直下） |
| `:feature:setting` | `com.punyo.nitechvacancyviewer.feature.setting` | なし |

`:core:data` の `<機能>.model` の配置規則と接尾辞規則は [依存ルールと契約](./enforcement.md) を参照してください。

Related: [ドキュメント索引](./index.md) · [依存ルールと契約](./enforcement.md) · [画面と feature の追加手順](./building-a-feature.md) · [開発環境とリリース](./development.md)
