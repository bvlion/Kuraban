# Kuraban

家の在庫を管理するAndroidアプリ。公開リポジトリ。

## モジュールと依存

- モジュールは `app` / `feature:items` / `feature:account` / `core:domain` / `core:data` / `core:ui`
- 依存の向きは `feature → domain ← data`。featureは `core:data` を参照しない
- `core:domain` は純粋なKotlin。Androidへの依存を入れない
- `app` だけはDIのために各モジュールを参照してよい
- feature同士は依存させない。画面遷移は `app` で組み立てる
- featureの中は画面ごとのパッケージに分ける（`feature:items` では `list` / `registration` / `edit`）。複数の画面で使う部品は `component`、行き先の定義は `navigation` に置く。テストも同じ構成にし、テスト全体で使う道具はfeatureの直下に置く

## 設計ルール

- 呼び出しは ViewModel → UseCase → Repository interface。ViewModelからRepositoryを直接呼ばない
- Repositoryのinterfaceは `core:domain` に置く。実装は `core:data` で `internal` にしてHiltでbindする
- 画面の状態は `sealed interface` のUiState。`StateFlow` で公開して `collectAsStateWithLifecycle` で受ける
- RouteはViewModelを扱う。Screenは状態とコールバックだけを受け取る
- 1 ActivityとNavigation Compose。遷移先は `@Serializable` の型で定義する
- 状態管理は Now in Android を参考にする（Repositoryの直接呼び出しは除く）
- ライブラリは公式情報で確認した最新の安定版。バージョンは `gradle/libs.versions.toml` に書く
- 仕様の判断が必要な場合は勝手に決めず確認する

## デザイン

- Material 3 Expressive の標準コンポーネントを使う。形と文字は既定に従う
- 色は端末の配色（dynamic color）の役割色を使う。固定の色を書かない（ランチャーアイコンの前景の白は除く）
- ストックの選択色は「あり」が `secondaryContainer`。「なし」は `errorContainer` で目立たせる
- タイトルを置くだけのヘッダ（TopAppBar）は作らない。edge-to-edge で内容を画面の端まで使う
- 一覧の行に繰り返し置く操作は、読み上げでどの行のものか分かるようにする

## コードスタイル

- インデントはスペース2つ（`.editorconfig` で指定）。自動生成される `gradlew` は対象外

## 読みやすさ

動いていても、初めて読む人が意図を読み取れないコードは直す。

- 名前だけで役割と中身が分かるようにする。全件と絞り込みのような違いは名前か引数で読めるようにする（全件は `allItems`、絞り込みは `GetItemsUseCase` に `StockFilter` を渡す）
- 引数なしで購読し続けるデータは、`observe…()` ではなく `val` のプロパティにする（`allItems`）
- データを取得する UseCase は `Get…UseCase` と名付ける
- ストックの有無の書き換えは、Repository・UseCase・ViewModel を通して `set` にそろえる（`setStockStatus`、`SetStockStatusUseCase`）
- 呼び出し側だけで引数の意味が分かるようにする。状態や条件は `Boolean` ではなく enum にする（`StockStatus`、`StockFilter`）
- ライブラリや Compose の慣習で `Boolean` を渡す引数は、名前付きで呼ぶ
- `first` / `second` のような位置で名付けない。値か役割で名付ける（テストの変数も同じ）
- 選択を伝えるコールバックは、位置や `Boolean` ではなく選ばれた値を渡す
- 名前を付ける前に、同じ役割の既存の名前や書き方を探してそろえる
- 押下をそのまま伝えるコールバックは `…Click`、選択は `…Select` にする。入力や確認を経て呼ぶものは操作の名前にする（`onSave`、`onDelete`）
- 既存のコードにない言葉を使うときは、名前だけで何をするか分かるか確かめる
- 1つのファイルと関数には役割を1つだけ持たせる。画面の部品はまとまりごとにファイルを分ける
- 名前がないと意味が分からない値や、一緒に変える値は定数にする。それ以外は直接書き、必要ならコメントで補う
- コメントに残すのは、コードや名前やテストから読み取れない理由と、interface を実装する側が守る約束だけにする。短く書く
- 経緯、比較して決めた過程、直した不具合の話はコメントに書かない
- 名前やコードや別のコメントの繰り返しは書かない

## Issue対応の進め方

- 作業ブランチで実装し、テストとビルドを通す
- 別のサブエージェントでレビューし、指摘を修正して再レビューする
  - 不具合だけでなく、命名と書き方が既存のコードとそろっているかも、変更箇所の周りを含めて確認する
- PRを作成する。マージはしない

## テストと検証

- UseCaseとViewModelにはテストを書く。Fakeは `core:domain` のtestFixturesを使う
- PRの前に `./gradlew test lintDebug assembleDebug` を通す

## 公開リポジトリの注意

- 個人や家庭の事情が分かる内容をコード・サンプルデータ・文書・PRに書かない
- サンプルデータは一般的な品名と店の種類にする
- `google-services.json`・署名鍵・APIキーはコミットしない
