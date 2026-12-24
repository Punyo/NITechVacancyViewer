# 画面と feature の追加手順

種別: guide

既存の `:feature:*` に画面を追加する場合と、新しい `:feature:<feature>` モジュールを追加する場合の手順です。パス・Gradle パス・namespace・accessor には小文字の `<feature>`、クラス名には `<Feature>` を使います（例: `<feature>` = `search`、`<Feature>` = `Search`）。依存ルールと禁止例は [依存ルールと契約](./enforcement.md) を参照してください。

## 既存 feature への画面追加

1. 画面パッケージ（例: `feature/<feature>/src/main/java/com/punyo/nitechvacancyviewer/feature/<feature>/<screen>/`）に `<Screen>Screen.kt` と、必要なら `<Screen>ScreenViewModel.kt` を作成します。モジュールと同じ名前の画面はパッケージ直下に置きます。
2. Composable は遷移先を知らず、`onBackPressed: () -> Unit` や `onNavigateTo<Target>: (...) -> Unit` の callback を引数で受け取ります。
3. ViewModel は `@HiltViewModel` とし、注入するのは `:core:domain` のインターフェースと UseCase のみにします。
4. 文字列リソースは参照する feature の `src/main/res/values/strings.xml` に置きます。複数の feature で共有する文言と共通コンポーネントだけを `:core:designsystem` に置きます。
5. `app/src/main/java/com/punyo/nitechvacancyviewer/ui/navigation/Navigation.kt` で、引数なしの画面は `ScreenDestinations` に追加し、引数ありの画面は route 定数と route 生成関数を追加したうえで `composable(...)` を登録します。引数に JSON 文字列を使うときの制約は [依存ルールと契約](./enforcement.md) を参照してください。
6. [開発環境とリリース](./development.md) の検証コマンドを実行します。

## 新しい feature モジュールの追加

1. `feature/<feature>/build.gradle.kts` を作成します。

   ```kotlin
   plugins {
       alias(libs.plugins.nitech.android.feature)
   }

   android {
       namespace = "com.punyo.nitechvacancyviewer.feature.<feature>"
   }

   dependencies {
       implementation(projects.core.domain)
       implementation(projects.core.model)
       implementation(projects.core.designsystem)
   }
   ```

2. `settings.gradle.kts` に `include(":feature:<feature>")` を追加します。
3. `app/build.gradle.kts` に `implementation(projects.feature.<feature>)` を追加します。
4. 「既存 feature への画面追加」の手順 1〜5 に従って画面を追加します。
5. 別の feature 内に画面を埋め込む場合は、feature 同士を依存させず、`:app` の `Navigation.kt` から slot（`content: @Composable (Modifier) -> Unit`）で渡します。

   ```kotlin
   // app/src/main/java/com/punyo/nitechvacancyviewer/ui/navigation/Navigation.kt
   MainScreen(
       /* ... */
       settingContent = { modifier ->
           SettingScreen(
               modifier,
               onSignedOut = { navController.navigate(ScreenDestinations.SignIn.name) },
           )
       },
   )
   ```

6. [開発環境とリリース](./development.md) の検証コマンドを実行します。

## ファイル配置の例

```text
feature/<feature>/
  build.gradle.kts
  src/main/
    java/com/punyo/nitechvacancyviewer/feature/<feature>/
      <screen>/
        <Screen>Screen.kt
        <Screen>ScreenViewModel.kt
    res/
      values/strings.xml
```

Related: [ドキュメント索引](./index.md) · [アーキテクチャ](./architecture.md) · [依存ルールと契約](./enforcement.md) · [開発環境とリリース](./development.md)
