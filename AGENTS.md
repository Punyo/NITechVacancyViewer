# AGENTS.md

NITechVacancyViewer は、名古屋工業大学の講義室予約状況を端末内に保存し、空き教室を確認する 8 モジュール構成の Android アプリです。

## 検証コマンド

CI と同じ検証コマンド（必要な JDK は [開発環境とリリース](./docs/development.md) を参照）:

```bash
./gradlew ktlintCheck testDebugUnitTest lintDebug assembleDebug assembleStaging
```

- `:core:model` と `:core:domain` は JVM モジュールであり、`testDebugUnitTest` ではテストが実行されない。JVM モジュールのテストは `./gradlew :core:model:test :core:domain:test` で実行する（CI には未登録。詳細は [開発環境とリリース](./docs/development.md)）。
- コード整形は ktlint（`.editorconfig`）に従うこと。
- リリース用 AAB のビルドでは `--no-configuration-cache` を付けること（`:app:bundleRelease --no-configuration-cache`）。

## 境界と参照先

コード変更前に、関連する正典ドキュメントを読むこと。

- モジュール構成・`build-logic`・パッケージ構成: [アーキテクチャ](./docs/architecture.md)
- 依存・境界ルール（R1〜R8）、命名、DI スコープ、契約と現行の制約: [依存ルールと契約](./docs/enforcement.md)
- 画面・feature 追加手順: [画面と feature の追加手順](./docs/building-a-feature.md)
- ビルド・テスト・リリース手順と正典ファイル案内: [開発環境とリリース](./docs/development.md)

絶対に破らない境界:

- `:core:model` と `:core:domain` に Android / Room / Gson の依存を追加しない。
- `:feature:*` から `:core:data` や他の `:feature:*` に依存させない。
- `gradle/libs.versions.toml` のバージョンや `app/build.gradle.kts` の `applicationId`・署名・ビルドタイプを無断で変更しない。
- 遷移引数の型は `core.model` に置き、`app/proguard-rules.pro` の `core.model.**` keep ルールを削除・変更したら `staging` ビルドで画面遷移を確認する。
- Room スキーマや `core/data/src/main/assets/lecture_room.db` を変更するときは、[依存ルールと契約](./docs/enforcement.md) の互換手順に従う。
- `app/release.keystore` を絶対にコミットしない（`.gitignore` の対象外）。
- `Release` ワークフローの実行、`v*` タグの作成、`gradle.properties` の `APP_VERSION_*` の変更は明示的な指示なしに行わない。

## `docs/` の編集規範

`docs/` を編集するときは、次の規範に従うこと。

- 各ページは `map`（構造）、`rules`（規範：`必須` / `禁止`）、`guide`（手順）のいずれか 1 種類に揃える。
- 1 トピック 1 正典を守る。他ページからは「詳細は X を参照」の肯定形でリンクし、「このページは扱わない」の否定形を使わない。
- バージョン番号・行数・ファイル数などの変わりやすい数値は転記せず、正典ファイル（`gradle/libs.versions.toml` など）を参照させる。
- `docs/` はフラット配置のプレーン Markdown とし、YAML frontmatter を使わない。
- 見出しは名詞句とし、状態表明や絵文字を入れない。
- 結論を事実として書き、調査過程の作業ログを書かない。
- パス・Gradle パス・namespace・accessor は小文字の `<feature>`、クラス名は `<Feature>`（例: `search` / `Search`）を使い、`Xxx` を使わない。
- 図を色分けするときは 1 行の凡例を添える。
- `index.md` 以外の各ページ末尾に `Related:` フッター（`./xxx.md` を中黒区切り）を置く。
- ページ追加・改名時は [ドキュメント索引](./docs/index.md) を同時に更新し、見出しとリンク文言を一致させる。
