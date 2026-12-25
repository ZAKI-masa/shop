# shop アプリケーション シーケンス図集

`shop` アプリケーションの主な処理の流れを、初心者にも追いやすいよう簡潔にまとめたシーケンス図集です。  
関連資料: [かんたん全体図](./overview.md) / [画面設計書](./screen_design.md) / [クラス図](./class-diagram.md)

---

## 1. ログイン制限・ログイン・ログアウト

ログイン画面や CSS 以外のすべての画面・送信処理は、最初に `LoginInterceptor` がログイン状態を確認します。

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant Guard as LoginInterceptor
    participant Ctrl as SessionController
    participant Session as HttpSession
    participant View as ログイン画面

    Note over User,View: 1. 未ログインで商品画面を開こうとした場合
    User->>Guard: 商品画面を開く（または送信する）
    Guard->>Session: ログイン情報を確認
    Session-->>Guard: 未ログイン
    Guard-->>User: ログイン画面へ移動

    Note over User,View: 2. ログインする
    User->>Ctrl: ユーザーIDとパスワードを送信
    alt 入力エラーまたはID・パスワード不一致
        Ctrl-->>User: 入力エラー付きでログイン画面へ戻る
    else 認証成功
        Ctrl->>Session: ユーザーIDを保存
        Ctrl-->>User: 商品一覧画面へ移動
    end

    Note over User,View: 3. ログアウトする
    User->>Guard: ログアウトを押す
    Guard->>Ctrl: ログイン済みのため許可
    Ctrl->>Session: セッションを破棄
    Ctrl-->>User: 完了メッセージ付きでログイン画面へ移動
    Note over User,Guard: 保護画面にはキャッシュ無効化ヘッダを付与しているため<br/>「戻る」を押してもログイン画面へ戻される
```

---

## 2. 商品一覧・検索・ページ分け

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant Ctrl as ItemController
    participant ItemRepo as ItemRepository
    participant CatRepo as CategoryRepository
    participant DB as データベース
    participant View as 商品一覧画面

    User->>Ctrl: 一覧表示・検索・ページ切り替え
    Ctrl->>ItemRepo: 条件に合う商品を10件ずつ取得
    ItemRepo->>DB: 商品を検索（件数・ページ範囲）
    DB-->>ItemRepo: 検索結果ページを返す
    ItemRepo-->>Ctrl: 商品一覧とページ情報
    Ctrl->>CatRepo: カテゴリ一覧を取得
    CatRepo->>DB: カテゴリ一覧を検索
    DB-->>CatRepo: カテゴリ一覧を返す
    CatRepo-->>Ctrl: カテゴリ一覧
    Ctrl->>View: 検索結果・条件・カテゴリを渡す
    alt 1件以上ある
        View-->>User: 商品テーブルとページ切り替えを表示
    else 0件
        View-->>User: 見つからない案内と条件クリアボタンを表示
    end
```

---

## 3. 商品の新規登録・編集（入力チェック付き）

新規登録と編集はどちらも、入力チェックとカテゴリ存在確認を通過したときだけ保存します。

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant Ctrl as ItemController
    participant CatRepo as CategoryRepository
    participant ItemRepo as ItemRepository
    participant DB as データベース
    participant View as 画面（HTML）

    User->>Ctrl: 登録・編集フォームを送信
    Note right of Ctrl: 商品名・価格・カテゴリの入力チェックを実行
    Ctrl->>CatRepo: 選んだカテゴリがあるか確認
    CatRepo->>DB: カテゴリを検索
    DB-->>CatRepo: 検索結果を返す
    CatRepo-->>Ctrl: 確認結果

    alt 編集対象の商品が存在しない
        Ctrl->>View: 商品なし画面（404）を表示
        View-->>User: 日本語の案内画面と一覧へ戻るボタン
    else 入力エラーあり・またはカテゴリなし
        Ctrl-->>User: 保存せず入力値を残して項目近くにエラー表示
    else 入力OK
        Ctrl->>ItemRepo: 商品を保存
        ItemRepo->>DB: 登録または更新
        DB-->>ItemRepo: 完了
        ItemRepo-->>Ctrl: 保存済み商品
        Ctrl-->>User: 完了メッセージ付きで商品詳細画面へ移動
    end
```

---

## 4. 商品の削除（確認ダイアログ）と商品なし画面

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant Dialog as 確認ダイアログ
    participant Ctrl as ItemController
    participant ItemRepo as ItemRepository
    participant DB as データベース
    participant View as 画面（HTML）

    User->>Dialog: 一覧または詳細で「削除」を押す
    Dialog-->>User: 商品名と赤い「削除する」ボタンを表示
    alt 「キャンセル」を押す
        Dialog-->>User: 何もせずダイアログを閉じる
    else 「削除する」を押す
        Dialog->>Ctrl: 削除を送信
        Ctrl->>ItemRepo: 対象の商品があるか確認
        ItemRepo->>DB: 商品を検索
        DB-->>ItemRepo: 検索結果を返す
        ItemRepo-->>Ctrl: 確認結果
        alt 商品が存在する
            Ctrl->>ItemRepo: 商品を削除
            ItemRepo->>DB: 削除を実行
            DB-->>ItemRepo: 削除完了
            Ctrl-->>User: 完了メッセージ付きで商品一覧へ移動
        else 商品が存在しない
            Ctrl->>View: 商品なし画面（404）を表示
            View-->>User: 日本語の案内画面と一覧へ戻るボタン
        end
    end
```
