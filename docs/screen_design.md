# shop アプリケーション 画面設計書

お店の人が使う商品管理システム（Spring Boot + Thymeleaf + Spring Data JPA + SQLite）の画面設計書です。  
関連資料: [かんたん全体図](./overview.md) / [クラス図](./class-diagram.md) / [シーケンス図集](./sequence_diagrams.md)

---

## 1. 基本方針・前提条件

| 項目 | 内容 |
| :--- | :--- |
| ベースURL | `http://localhost:7777/shop`（`server.port=7777`, `server.servlet.context-path=/shop`） |
| 画面デザイン | 薄いグレー背景に白いカード・ゆったりした余白（ロゴや画像は不使用）。PC中心、スマホ幅でも崩れないレスポンシブ対応 |
| 共通スタイル | `src/main/resources/static/css/app.css`（すべての色を先頭の `:root` 変数に集約） |
| ログイン制限 | ログイン画面（`/login`）と静的ファイル等を除き**全画面ログイン必須**（`LoginInterceptor`）。ログアウト後はキャッシュ無効化によりブラウザ「戻る」でも商品画面へ戻れない |
| 認証方式 | 現行のセッション認証を維持（`userId = 1001` / `password = abc123`） |
| ページ分け | 1 ページあたり 10 件（`ShopConfig` の既定値 `PageRequest.of(0, 10)`） |

---

## 2. 画面一覧

URL はコンテキストパス `/shop` 以降のパスです。

| 画面ID | 画面名 | テンプレート | URL | Controller | 共通レイアウト |
| :--- | :--- | :--- | :--- | :--- | :---: |
| SCR-01 | ログイン画面 | `session/login.html` | `GET /login`<br>`POST /login` | `SessionController` | なし（中央カード） |
| SCR-02 | 商品一覧画面 | `items/item_paging_list.html` | `GET /`（`/items` へ移動）<br>`GET /items`（`?keyword=&categoryId=&page=`） | `IndexController`<br>`ItemController` | あり |
| SCR-03 | 商品詳細画面 | `items/item.html` | `GET /items/{id}` | `ItemController` | あり |
| SCR-04 | 商品新規登録画面 | `items/create_input.html` | `GET /items/new`<br>`POST /items` | `ItemController` | あり |
| SCR-05 | 商品編集画面 | `items/update_input.html` | `GET /items/{id}/edit`<br>`POST /items/{id}/update` | `ItemController` | あり |
| ERR-01 | 商品なし画面（404） | `items/not_found.html` | 存在しない商品 ID へのアクセス時 | `ItemController` | あり |
| ERR-02 | ページなし・エラー画面 | `error/404.html`<br>`error/error.html` | 存在しない URL・不正パラメータ・予期しないエラー時 | Spring Boot Error / `ShopExceptionHandler` | あり |

### 画面を持たない処理（リダイレクト専用）

| 処理名 | URL | Controller | 動作 |
| :--- | :--- | :--- | :--- |
| ログアウト | `GET /logout` | `SessionController#logout` | セッション破棄後、完了メッセージ付きで `/login` へ移動 |
| 商品削除 | `POST /items/{id}/delete` | `ItemController#deleteComplete` | 存在確認後に削除し、完了メッセージ付きで `/items` へ移動（存在しない場合は ERR-01） |

---

## 3. 画面遷移図

```mermaid
flowchart TD
    LOGIN["SCR-01 ログイン画面"]
    LIST["SCR-02 商品一覧画面"]
    DETAIL["SCR-03 商品詳細画面"]
    CREATE["SCR-04 商品新規登録画面"]
    EDIT["SCR-05 商品編集画面"]
    ERR["ERR-01/02 日本語案内画面"]

    LOGIN -->|"ログイン成功"| LIST
    LIST -->|"ログアウト"| LOGIN

    LIST -->|"新規登録ボタン"| CREATE
    LIST -->|"商品名リンク"| DETAIL
    LIST -->|"編集ボタン"| EDIT
    LIST -->|"削除ボタン -> 確認ダイアログで削除する"| LIST
    LIST -->|"検索・絞り込み・ページ切替"| LIST

    DETAIL -->|"編集ボタン"| EDIT
    DETAIL -->|"削除ボタン -> 確認ダイアログで削除する"| LIST
    DETAIL -->|"一覧へ戻る"| LIST

    CREATE -->|"登録成功"| DETAIL
    CREATE -->|"キャンセル"| LIST

    EDIT -->|"更新成功"| DETAIL
    EDIT -->|"キャンセル"| DETAIL

    DETAIL -->|"存在しない商品ID"| ERR
    ERR -->|"商品一覧へ戻る"| LIST
```

---

## 4. 共通レイアウトとボタン・配色ルール

- **共通レイアウト（`layout.html`）**:
  - 上部ヘッダー（`header.html`）：左に「shop 商品管理」、右に「ユーザーID: 1001」と「ログアウト」ボタン
  - 左メニュー（`sidebar.html`）：「商品一覧」「新規登録」（現在の画面を強調表示。スマホ幅では上部横並び）
  - 下部フッター（`footer.html`）：「shop 商品管理」
- **表記・ボタンルール**:
  - 登録への導線は左メニュー・一覧右上ともに **「新規登録」** に統一
  - 一覧・詳細の「削除」ボタンは **赤い文字と赤い枠線（`.btn-danger-outline`）**
  - 削除確認ダイアログ内の「削除する」ボタンは **赤塗りつぶし（`.btn-danger`）**
  - 一覧テーブルの「価格」見出し・値は **右寄せ（`.col-price`）**
  - 色はすべて `app.css` 先頭の `:root` CSS 変数に集約

---

## 5. 各画面の主な仕様

### SCR-01: ログイン画面（`session/login.html`）
- 左メニューなしの中央白カード構成。ログアウト直後は上部に「ログアウトしました。」を表示。
- **入力項目**: ユーザーID（`@Max(9999)` / 数値）、パスワード（`@NotBlank`, `@Size(max=16)`, 半角英数字）。クラス制約 `@Login` で `1001 / abc123` を検証。
- 入力エラー時は各項目の近くに赤文字エラー、認証不一致時はフォーム上部に赤バナーを表示（PRG パターンで再読み込み安全）。

### SCR-02: 商品一覧画面（`items/item_paging_list.html`）
- 上部に「商品名で検索」「カテゴリ絞り込み」「検索」「クリア」、右上に「新規登録」ボタン、直下に完了・エラーメッセージ枠を配置。
- テーブル列：ID・商品名（詳細リンク）・カテゴリ（バッジ）・価格（右寄せ）・操作（「編集」＋赤枠「削除」）。
- 検索条件を保ったまま 1 ページ 10 件でページ切り替え可能。
- 検索結果が 0 件のときは「条件に合う商品が見つかりませんでした」と「検索条件をクリア」ボタンを表示。

### SCR-03: 商品詳細画面（`items/item.html`）
- 登録・更新完了直後は上部に緑の完了メッセージを表示。
- 表示項目：商品番号・商品名・カテゴリ・価格。
- 操作ボタン：「編集」「削除（赤枠・確認ダイアログ付き）」「一覧へ戻る」。

### SCR-04: 商品新規登録画面（`items/create_input.html`）
- 入力項目：商品名（必須・100文字以内）、価格（必須・0〜9999999円の整数）、カテゴリ（必須・`CategoryRepository` から取得した一覧プルダウン＋サーバー側存在確認）。
- 入力エラー時は保存せず、入力値を保持したまま各項目の近くに赤文字エラーを表示（PRG）。登録成功時は完了メッセージ付きで詳細画面へ移動。

### SCR-05: 商品編集画面（`items/update_input.html`）
- 現在の商品名・価格・カテゴリを初期表示し、**カテゴリを含めてすべて変更可能**。
- 新規登録と同じ入力チェック・カテゴリ存在確認を適用。エラー時は保存せず項目近くへエラー表示（PRG）。更新成功時は完了メッセージ付きで詳細画面へ移動。

### ERR-01 / ERR-02: 日本語案内画面（`items/not_found.html`, `error/404.html`, `error/error.html`）
- 存在しない商品 ID（詳細・編集・更新・削除）や存在しない URL・不正パラメータ・エラー発生時に、英語エラー画面を出さず日本語の案内文と「商品一覧へ戻る」ボタンを表示。
