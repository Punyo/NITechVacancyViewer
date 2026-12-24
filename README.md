# NITechVacancyViewer

名古屋工業大学の講義室予約状況を取得して端末内に保存し、ログイン操作を挟まずに空き講義室や建物別の空室数を確認できるAndroidアプリです。

<p>
  <img src="https://punyo.github.io/works/nitechvacancyviewer/featuregraphic1.png" alt="NITechSearch 紹介画像 1" width="48%">
  <img src="https://punyo.github.io/works/nitechvacancyviewer/featuregraphic2.png" alt="NITechSearch 紹介画像 2" width="48%">
</p>

詳細は[こちら](https://punyo.github.io/works/nitechvacancyviewer)

## アーキテクチャ

[Now in Android](https://github.com/android/nowinandroid)をベースとし、Android公式ドキュメントや国内・海外企業のマルチモジュール化事例も参考にして、このアプリの規模に合うよう以下のように構築しました。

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

| モジュール | 責務 |
| --- | --- |
| `:app` | `Application`、`MainActivity`、`NavHost`による画面遷移の設定、ビルドタイプと署名 |
| `:feature:startup` | 初期化画面とサインイン画面 |
| `:feature:main` | メイン画面、建物別空室一覧、教室一覧、予約詳細表 |
| `:feature:setting` | 設定画面とOSSライセンス画面への遷移 |
| `:core:data` | Repositoryの実装、Room、DataStore、Tinkでの暗号化、認証通信、WebViewでの取得、HTML解析 |
| `:core:designsystem` | Material 3のテーマと共通UI部品 |
| `:core:domain` | Repositoryのinterface、結果型、`InitializeRoomsDataUseCase` |
| `:core:model` | 業務モデルと空き判定の計算（`VacancyRules.kt`） |

## ドキュメント

- [開発ドキュメントと設計ルールの索引](./docs/index.md)
- [開発環境、主要技術スタック、ビルド・CI・リリース手順](./docs/development.md)
