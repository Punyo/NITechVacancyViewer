# 開発環境とリリース

種別: guide

設定の正典ファイル案内、ビルドと CI 検証、自動テスト、Google Play リリース手順を説明します。

## 開発設定の正典ファイル

バージョン番号などの変わりやすい値は転記せず、各設定ファイルを正典とします。

| 項目 | 正典ファイル |
| --- | --- |
| JDK | CI は `.github/actions/setup-gradle-jdk/action.yml`、ローカルは `build-logic/convention/build.gradle.kts` の `sourceCompatibility` 以上 |
| Gradle | `gradle/wrapper/gradle-wrapper.properties` |
| SDK・Java バイトコード互換 | `build-logic/convention/src/main/kotlin/com/punyo/nitechvacancyviewer/buildlogic/KotlinAndroid.kt`、`app/build.gradle.kts` |
| プラグイン・ライブラリのバージョン | `gradle/libs.versions.toml` |
| ビルドタイプ・署名 | `app/build.gradle.kts` |

## ビルドタイプ

| ビルドタイプ | R8 最適化 | 署名 | `versionNameSuffix` |
| --- | --- | --- | --- |
| `debug` | 無効 | debug | `-debug` |
| `staging` | 有効 | debug | `-staging` |
| `release` | 有効 | `release`（`./app/release.keystore`） | `-release` |

`staging` は library モジュール側の `release` バリアントにフォールバックします。R8 最適化と keep ルールの挙動を debug 署名で確認するときに使います。

## ビルドと CI 検証

`.github/workflows/ci.yml` は `master` への push と `master` 向け PR で次のコマンドを実行します（ジョブ名: `Lint, test, and build`）。

```bash
./gradlew ktlintCheck testDebugUnitTest lintDebug assembleDebug assembleStaging
```

ローカルで自動整形する場合は次を実行します。

```bash
./gradlew ktlintFormat
```

## 自動テスト

- Android ユニットテスト: `testDebugUnitTest` で実行します（CI でも実行します）。
- JVM モジュールのテスト（`:core:model`、`:core:domain`）: `testDebugUnitTest` の対象外です。テスト実行は次のコマンドを使います（CI には未登録）。`testImplementation` を持つのは `:app` のみのため、他のモジュールに単体テストを追加するときは `testImplementation(libs.junit)` も追加します。

  ```bash
  ./gradlew :core:model:test :core:domain:test
  ```

- 計装テスト（`androidTest`）: `:core:data` に `UserCredentialsLocalDataSourceTest.kt` があります。Android Keystore のマスターキー消失時に keyset を破棄し、再保存で復旧できることを検証します。実機またはエミュレータ上で次を実行します。

  ```bash
  ./gradlew :core:data:connectedDebugAndroidTest
  ```

## リリース手順

`.github/workflows/release.yml` の手動実行（`workflow_dispatch`）で Google Play の `production` トラックへ公開します。

1. `gradle.properties` の `APP_VERSION_NAME`（SemVer `X.Y.Z`）と `APP_VERSION_CODE`（正の整数）を更新します。
2. `whatsnew/whatsnew-ja-JP` を更新します（空不可・500 文字以内。`workflow_dispatch` の入力 `whats_new` で上書き可能です）。
3. GitHub Actions から `Release` ワークフローを実行します。ワークフローは次の順で処理します。
   - バージョン形式とタグ `v<APP_VERSION_NAME>` の未存在を検証
   - `whatsnew/whatsnew-ja-JP` の文字数を検証
   - Secrets から `./app/release.keystore` を復元し、`./gradlew :app:bundleRelease --no-configuration-cache` で AAB と `mapping.txt` を生成（実行後に keystore を削除）
   - `r0adkll/upload-google-play` で `production` トラックへアップロード
   - `v<APP_VERSION_NAME>` タグと GitHub Release を作成

Related: [ドキュメント索引](./index.md) · [アーキテクチャ](./architecture.md) · [依存ルールと契約](./enforcement.md) · [画面と feature の追加手順](./building-a-feature.md)
