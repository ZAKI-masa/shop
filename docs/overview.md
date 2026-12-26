# shop アプリケーション かんたん全体図（初心者向け）

お店の人が使う商品管理システム（`shop`）の仕組みを、シンプルにつかむための入門ドキュメントです。  
詳しい仕様は [画面設計書](./screen_design.md)・[クラス図](./class-diagram.md)・[シーケンス図集](./sequence_diagrams.md) を参照してください。

---

## 1. 画面遷移図

```mermaid
flowchart TD
    LOGIN["ログイン画面"]
    LIST["商品一覧"]
    DETAIL["商品詳細"]
    CREATE["商品登録"]
    EDIT["商品編集"]
    NOTFOUND["商品なし画面"]

    LOGIN -->|"ログイン成功"| LIST
    LIST -->|"ログアウト"| LOGIN
    LIST -->|"新規登録を押す"| CREATE
    LIST -->|"商品名を押す"| DETAIL
    LIST -->|"編集を押す"| EDIT
    LIST -->|"削除を確認して実行"| LIST
    DETAIL -->|"編集を押す"| EDIT
    DETAIL -->|"削除を確認して実行"| LIST
    DETAIL -->|"存在しない商品"| NOTFOUND
    NOTFOUND -->|"一覧へ戻る"| LIST
    CREATE -->|"登録成功"| DETAIL
    EDIT -->|"更新成功"| DETAIL
```

ログイン画面以外はすべてログインが必要で、ログアウトするとログイン画面へ戻ります。
商品一覧を中心に、新規登録・詳細・編集・確認付き削除をすべてボタン操作だけで行き来できます。
存在しない商品やページを開いたときは日本語の案内画面が表示され、ボタンから一覧へ戻れます。

---

## 2. クラス図

```mermaid
classDiagram
    direction LR

    class ItemController
    class ItemForm
    class ItemRepository
    class CategoryRepository
    class Item
    class Category

    ItemController --> ItemForm : 入力とチェックに使う
    ItemController --> ItemRepository : 商品の検索・保存・削除を頼む
    ItemController --> CategoryRepository : カテゴリの取得・確認を頼む
    ItemRepository --> Item : 商品を扱う
    CategoryRepository --> Category : カテゴリを扱う
    Item --> Category : カテゴリに属する
```

商品管理の中心となる 6 つのクラスの役割分担です。
画面の操作を受け取る `ItemController` が、入力チェック用の `ItemForm` とデータベース係の 2 つの `Repository` をつなぎます。
データは「商品（`Item`）」と「カテゴリ（`Category`）」に分かれており、各商品は 1 つのカテゴリに属します。

---

## 3. シーケンス図（商品を登録する流れ）

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant Ctrl as ItemController
    participant CatRepo as CategoryRepository
    participant ItemRepo as ItemRepository
    participant DB as データベース
    participant View as 画面（HTML）

    Note over User,View: 1. 登録画面を開く
    User->>Ctrl: 新規登録画面を開きたい
    Ctrl->>CatRepo: カテゴリ一覧を取得
    CatRepo->>DB: カテゴリ一覧を検索
    DB-->>CatRepo: カテゴリ一覧を返す
    CatRepo-->>Ctrl: カテゴリ一覧を返す
    Ctrl->>View: カテゴリ一覧を渡して表示
    View-->>User: 新規登録画面を表示

    Note over User,View: 2. 入力して登録する
    User->>Ctrl: 商品名・価格・カテゴリを送信
    Ctrl->>CatRepo: 選んだカテゴリがあるか確認
    CatRepo->>DB: カテゴリを検索
    DB-->>CatRepo: 検索結果を返す
    CatRepo-->>Ctrl: 検索結果を返す

    alt 入力エラーなし・カテゴリあり
        Ctrl->>ItemRepo: 商品を保存
        ItemRepo->>DB: 商品を登録
        DB-->>ItemRepo: 登録完了
        ItemRepo-->>Ctrl: 保存完了
        Ctrl-->>User: 完了メッセージ付きで商品詳細へ移動
    else 入力エラーあり・またはカテゴリなし
        Ctrl-->>User: 保存せず入力エラー付きで登録画面へ戻る
    end
```

まず新規登録画面を開くときに、プルダウンに表示するカテゴリ一覧をデータベースから取得します。
送信後は商品名・価格・カテゴリの入力チェックとカテゴリ存在確認を行い、問題なければ保存して商品詳細へ移動します。
入力ミスや存在しないカテゴリだった場合は保存せず、入力値を残したまま項目の近くにエラーを表示します。
