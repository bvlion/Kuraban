# Kuraban（蔵番）

家の在庫を「ある・ない」で管理するAndroidアプリです。数量は数えません。
切らしたものと買う場所がひと目で分かることを目指しています。

## 現在できること

- 商品の一覧表示（商品名・購入場所・ストックの有無）
- 「あり」「なし」の切り替え
- 「なし」の商品をほかのアプリへ共有（送るのは商品名。共有した商品は、薄くした共有アイコンに大きなチェックマークが重なる）
- 共有のチェックは、共有のボタンを押すか、ストックを「あり」に切り替えると外れる（ボタンで外した後にもう一度押すと共有する）
- 商品の登録（商品名・購入場所・ストックの有無。購入場所は任意）
- 商品の編集（一覧の行を押して商品名と購入場所を変更）
- 商品の削除（編集画面から。確認してから削除）
- 下部のツールバーで「すべて」と「なしのみ」を切り替え
- Googleアカウントでのログインとログアウト（下部のツールバー）。ログインしなくても使え、未ログインの間は匿名ログインになる
- 初めて使うGoogleアカウントは匿名のアカウントに紐づける。登録済みのアカウントは、そのアカウントでログインする
- 初回の起動とログアウトの直後は通信が必要（匿名ログインに失敗すると、成功するまでダイアログを閉じられない）

データはメモリ上の仮実装です。アプリのプロセスが終了すると初期値に戻ります。

## アーキテクチャ

矢印はモジュールの依存の向きを表します。

```mermaid
graph TD
  app[":app<br>DIの組み立てとナビゲーション"]
  items[":feature:items<br>画面とViewModel"]
  account[":feature:account<br>匿名ログインとログイン・ログアウト"]
  ui[":core:ui<br>テーマと画面の共通の部品"]
  domain[":core:domain<br>モデル・UseCase・Repository interface<br>純粋なKotlin"]
  data[":core:data<br>Repositoryの実装"]

  app --> items
  app --> account
  app --> data
  app --> domain
  app --> ui
  items --> domain
  items --> ui
  account --> domain
  account --> ui
  data --> domain
```

画面のデータは次のように流れます。

```mermaid
graph LR
  Screen -- 操作 --> ViewModel
  ViewModel -- 呼び出し --> UseCase
  UseCase -- interface --> Repository
  Repository -. Flow .-> UseCase
  UseCase -. Flow .-> ViewModel
  ViewModel -. UiState .-> Screen
```

## 技術選定の理由

| 選んだもの | 理由 |
| --- | --- |
| KotlinとJetpack Compose | Android公式の推奨構成。状態から画面を組み立てられる |
| 1 ActivityとNavigation Compose | 画面遷移を型付きの定義にまとめられる |
| Material 3 Expressiveとdynamic color | 最新のデザインを標準コンポーネントで実現できる。端末の配色になじむ |
| Hilt | 依存関係の不足をビルド時に検出できる |
| Firebase Authentication | ログインせずに使い始められる。後からGoogleアカウントに紐づけても利用者のIDが変わらない |
| マルチモジュール | 依存の向きをGradleで強制できる |
| `feature → domain ← data` | データの保存先を差し替えても画面に影響しない |
| UseCaseの層 | 絞り込みなどのロジックをViewModelと切り離してテストできる |
| `sealed interface` のUiStateと `StateFlow` | 画面の状態が1か所に集まる。分岐の漏れはコンパイラが検出する |
| RouteとScreenの分離 | ScreenはViewModelに依存しないためプレビューしやすい |

状態管理は [Now in Android](https://github.com/android/nowinandroid) を参考にしました。
一方でViewModelはRepositoryを直接呼ばず、必ずUseCaseを経由させています。

## ビルドとテスト

必要な環境は次のとおりです。

- JDK 25（`gradle/gradle-daemon-jvm.properties` で指定）
- Android SDK Platform 37.2（対応端末はAndroid 12以上）

ログインにFirebase Authenticationを使います。Firebaseのプロジェクトは、開発用と公開用に分けています。

| ビルド | パッケージ名 | Firebaseのプロジェクト | 設定ファイル |
| --- | --- | --- | --- |
| debug | `net.ambitious.android.kuraban.debug` | `b-kuraban-staging` | `app/src/debug/google-services.json` |
| release | `net.ambitious.android.kuraban` | `b-kuraban` | `app/src/release/google-services.json` |

設定ファイルはコミットしません。使うビルドのプロジェクトごとに、次の準備をします。

1. Firebaseのプロジェクトを作り、上の表のパッケージ名のAndroidアプリと、そのビルドの署名鍵のSHA-1を登録する
2. Authenticationで「匿名」と「Google」を有効にする
3. `google-services.json` をダウンロードして上の場所に置く（2より前に取得したファイルはウェブクライアントIDがないため、ビルドできません）

```sh
./gradlew test lintDebug assembleDebug
```

PRと `main` へのpushでは、GitHub Actionsが同じ確認に加えて `assembleRelease` を実行します。CIはダミーの `google-services.json` を作るので、Googleへのログインはできません。

利用しているライブラリとバージョンは [`gradle/libs.versions.toml`](gradle/libs.versions.toml) にまとめています。
