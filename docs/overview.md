# shop アプリケーション かんたん全体図（初心者向け）

`shop` アプリケーションの仕組みを、できるだけシンプルにつかむための入門ドキュメントです。  
詳しい仕様は [画面設計書](./screen_design.md)・[クラス図](./class-diagram.md)・[シーケンス図集](./sequence_diagrams.md) を参照してください。

---

## 1. 画面遷移図

```mermaid
flowchart TD
    TOP["トップページ"]
    LOGIN["ログイン画面"]
    LIST["商品一覧"]
    DETAIL["商品詳細"]
    CREATE["商品登録"]
    UPDATE["商品編集"]
    DELETE["商品削除"]

    TOP -->|"ログインを開く"| LOGIN
    LOGIN -->|"ログイン成功"| TOP
    LOGIN -->|"入力エラーで戻る"| LOGIN
    TOP -->|"ログアウトする"| TOP

    LIST -->|"ページを切り替える"| LIST
    CREATE -->|"登録完了"| DETAIL
    CREATE -->|"カテゴリ不正で戻る"| CREATE
    UPDATE -->|"更新完了"| DETAIL
    DELETE -->|"削除完了"| LIST
```

トップページとログイン画面の行き来に加え、商品管理の各画面が処理後にどの画面へ移るかを示しています。
商品の登録・編集が終わると商品詳細へ進み、削除が終わると商品一覧へ戻ります（一覧・検索・ページングは「商品一覧」にまとめています）。
登録時に存在しないカテゴリが送られた場合は、保存せず商品登録画面へ戻ります。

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

    ItemController --> ItemForm : 入力を受け取る
    ItemController --> ItemRepository : 商品の取得・保存を頼む
    ItemController --> CategoryRepository : カテゴリの取得を頼む
    ItemRepository --> Item : 商品を扱う
    CategoryRepository --> Category : カテゴリを扱う
    Item --> Category : カテゴリに属する
```

商品管理の中心となる 6 つのクラスの役割分担です。
画面からの操作を受け取る `ItemController` が、入力用の `ItemForm` とデータベース係の 2 つの `Repository` をつなぎます。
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
    User->>Ctrl: 登録画面を開きたい
    Ctrl->>CatRepo: カテゴリ一覧を取得
    CatRepo->>DB: カテゴリ一覧を検索
    DB-->>CatRepo: カテゴリ一覧を返す
    CatRepo-->>Ctrl: カテゴリ一覧を返す
    Ctrl->>View: カテゴリ一覧を渡して表示
    View-->>User: 新規登録画面を表示

    Note over User,View: 2. 入力して登録する
    User->>Ctrl: 商品名・価格・カテゴリを送信
    Ctrl->>CatRepo: 選んだカテゴリを確認
    CatRepo->>DB: カテゴリを検索
    DB-->>CatRepo: 検索結果を返す
    CatRepo-->>Ctrl: 検索結果を返す

    alt カテゴリが存在する
        Ctrl->>ItemRepo: 商品を保存
        ItemRepo->>DB: 商品を登録
        DB-->>ItemRepo: 登録完了
        ItemRepo-->>Ctrl: 保存完了
        Ctrl-->>User: 商品詳細画面へ移動
    else カテゴリが存在しない
        Ctrl-->>User: 登録画面へ戻る
    end
```

まず登録画面を開くときに、プルダウンに表示するカテゴリ一覧をデータベースから取得します。
送信後は選んだカテゴリがデータベースに存在するかを確かめ、問題なければ商品を保存して詳細画面へ移動します。
存在しないカテゴリだった場合は保存せず、もう一度登録画面へ戻ります。
