# shop アプリケーション 画面設計書（As-Is）

本ドキュメントは、`shop` アプリケーション（Spring Boot + Thymeleaf + Spring Data JPA + SQLite）の現行実装に基づく画面設計書です。  
既存の [クラス図](./class-diagram.md) および [シーケンス図集](./sequence_diagrams.md) と併せて、画面構成・画面遷移・各画面の入出力項目およびバリデーション仕様を整理しています。

---

## 1. 概要・前提条件

| 項目 | 設定・仕様 |
| :--- | :--- |
| アプリケーション名 | `shop` |
| ベースURL | `http://localhost:7777/shop`（`server.port=7777`, `server.servlet.context-path=/shop`） |
| テンプレートエンジン | Thymeleaf（`spring.thymeleaf.cache=false`） |
| テンプレート配置先 | `src/main/resources/templates/`（全13ファイル：画面9種＋共通レイアウト4種） |
| 静的リソース配置先 | `src/main/resources/static/`（`css/layout.css`, `css/style.css`, `js/shop.js`） |
| セッション属性 | `userId`（`Integer`型。ログイン成功時に `1001` を格納、ログアウト時にセッション破棄） |
| ページング既定値 | `page=0`, `size=10`（`ShopConfig` の `PageableHandlerMethodArgumentResolver` で設定） |

---

## 2. 画面一覧

### 2.1 画面テンプレート一覧（全9画面）

URL はコンテキストパス `/shop` 以降のパスを記載しています。

| 画面ID | 画面名 | テンプレート | 対応エンドポイント | Controller#Method | 共通レイアウト | CSS / JS |
| :--- | :--- | :--- | :--- | :--- | :---: | :--- |
| SCR-001 | トップページ | `index.html` | `GET /` | `IndexController#index` | あり | `layout.css` |
| SCR-002 | ログイン画面 | `session/login.html` | `GET /login`<br>`POST /login` | `SessionController#login`<br>`SessionController#doLogin` | なし | なし |
| SCR-003 | 商品一覧画面 | `items/item_list.html` | `GET /items/findAll`<br>`GET /items/findByPrice/{price}`<br>`GET /items/findByNameAndPrice/{name}/{price}`<br>`GET /items/findByNameLike/{name}` | `ItemController#showItemList`<br>`ItemController#showItemListByPrice`<br>`ItemController#showItemListfindByNameAndPrice`<br>`ItemController#showItemListByNameLike` | なし | `style.css`<br>`shop.js` |
| SCR-004 | 商品詳細画面 | `items/item.html` | `GET /items/getOne/{id}` | `ItemController#showItem` | なし | なし |
| SCR-005 | カテゴリ付き商品一覧画面 | `items/item_category_list.html` | `GET /items/findItemAndCategory`<br>`GET /items/searchWithNamedQuery/{id}`<br>`GET /items/searchWithQuery/{id}` | `ItemController#showItemAndCategoryList`<br>`ItemController#searchWithNamedQuery`<br>`ItemController#searchWithQuery` | なし | なし |
| SCR-006 | ページング付き商品一覧画面 | `items/item_paging_list.html` | `GET /items/findAllPaging`（`?page={i}`） | `ItemPagingController#showItemPagingList` | なし | `style.css` |
| SCR-007 | 商品新規登録画面 | `items/create_input.html` | `GET /items/create/input`<br>`POST /items/create/complete` | `ItemController#createInput`<br>`ItemController#createComplete` | なし | なし |
| SCR-008 | 商品編集画面 | `items/update_input.html` | `GET /items/update/input/{id}`<br>`POST /items/update/complete/{id}` | `ItemController#updateInput`<br>`ItemController#updateComplete` | なし | なし |
| SCR-009 | 商品削除画面 | `items/delete_input.html` | `GET /items/delete/input`<br>`POST /items/delete/complete` | `ItemController#deleteInput`<br>`ItemController#deleteComplete` | なし | なし |

### 2.2 画面を持たない処理エンドポイント（リダイレクト専用）

| 処理名 | エンドポイント | Controller#Method | 処理概要・遷移先 |
| :--- | :--- | :--- | :--- |
| ログアウト処理 | `GET /logout` | `SessionController#logout` | `HttpSession#invalidate()` を実行し、`redirect:/`（SCR-001）へ遷移 |

---

## 3. 画面遷移図

現行実装では、認証系（SCR-001 ↔ SCR-002）および商品 CRUD・ページングのフォーム送信／リダイレクト遷移が定義されています。商品管理画面群（SCR-003〜SCR-009）の入口は URL 直接アクセスとなっています。

```mermaid
flowchart TD
    DIRECT["URL直接アクセス"]

    subgraph AUTH["認証・トップ系"]
        SCR001["SCR-001 トップページ (GET /)"]
        SCR002["SCR-002 ログイン画面 (GET/POST /login)"]
        LOGOUT["ログアウト処理 (GET /logout)"]
    end

    subgraph VIEW["商品閲覧・検索・ページング系"]
        SCR003["SCR-003 商品一覧 (GET /items/findAll 等)"]
        SCR004["SCR-004 商品詳細 (GET /items/getOne/{id})"]
        SCR005["SCR-005 カテゴリ付き商品一覧 (GET /items/findItemAndCategory 等)"]
        SCR006["SCR-006 ページング付き商品一覧 (GET /items/findAllPaging)"]
    end

    subgraph CRUD["商品登録・更新・削除系"]
        SCR007["SCR-007 商品新規登録 (GET /items/create/input)"]
        SCR008["SCR-008 商品編集 (GET /items/update/input/{id})"]
        SCR009["SCR-009 商品削除 (GET /items/delete/input)"]
    end

    DIRECT --> SCR001
    DIRECT --> SCR003
    DIRECT --> SCR004
    DIRECT --> SCR005
    DIRECT --> SCR006
    DIRECT --> SCR007
    DIRECT --> SCR008
    DIRECT --> SCR009

    SCR001 -->|"リンク: ログイン (GET /login)"| SCR002
    SCR001 -->|"リンク: ログアウト (GET /logout)"| LOGOUT
    LOGOUT -->|"302 Redirect /"| SCR001
    SCR002 -->|"認証成功 userId=1001 (302 Redirect /)"| SCR001
    SCR002 -->|"入力エラー (302 Redirect /login / PRG)"| SCR002

    SCR006 -->|"ページリンク (?page=i)"| SCR006

    SCR007 -->|"POST /items/create/complete -> 登録成功 (302 Redirect)"| SCR004
    SCR007 -->|"POST /items/create/complete -> 存在しないカテゴリ (302 Redirect)"| SCR007
    SCR008 -->|"POST /items/update/complete/{id} -> 302 Redirect"| SCR004
    SCR009 -->|"POST /items/delete/complete -> 302 Redirect"| SCR003
```

---

## 4. 共通レイアウト・静的リソース・メッセージ定義

### 4.1 共通レイアウト構成（4テンプレート）

`layout.html` が Thymeleaf のフラグメント `layout(body)` を定義しており、`header.html` / `sidebar.html` / `footer.html` を組み込んで 2 カラム構成を描画します。現在この共通レイアウトを適用しているのは **SCR-001（`index.html`）のみ** です。

| テンプレート | フラグメント名 | HTML要素ID | 表示内容 | スタイル（`layout.css`） |
| :--- | :--- | :--- | :--- | :--- |
| `layout.html` | `layout(body)` | `#container`, `#main` | 全体枠・`layout.css` 読み込み | `#main`: `float: left; height: 200px;` |
| `header.html` | `layout-header` | `#header` | テキスト「ヘッダー」 | `background-color: #ccffff; height: 80px;` |
| `sidebar.html` | `layout-sidebar` | `#sidebar` | テキスト「サイドバー」 | `background-color: #66ffff; float: left; height: 200px; width: 150px;` |
| `footer.html` | `layout-footer` | `#footer` | テキスト「フッター」 | `background-color: #ccffff; clear: left; height: 80px;` |

```text
+-------------------------------------------------------+
| #header (height: 80px, bg: #ccffff)                   |
|   ヘッダー                                            |
+---------------+---------------------------------------+
| #sidebar      | #main (height: 200px)                 |
| (w: 150px,    |   各画面の <body> 内容が差し込まれる  |
|  h: 200px,    |                                       |
|  bg: #66ffff) |                                       |
|   サイドバー  |                                       |
+---------------+---------------------------------------+
| #footer (height: 80px, bg: #ccffff, clear: left)      |
|   フッター                                            |
+-------------------------------------------------------+
```

### 4.2 個別静的リソース

| リソースファイル | 適用画面 | 内容・役割 |
| :--- | :--- | :--- |
| `static/css/layout.css` | SCR-001（`layout.html` 経由） | ヘッダー・サイドバー・メイン・フッターの配色および配置 |
| `static/css/style.css` | SCR-003, SCR-006 | `table.item`（赤背景 `background-color: red`）、`.paging`（中央揃え・インライン横並びのページリンク装飾） |
| `static/js/shop.js` | SCR-003 | 画面読み込み時に `alert("Hello Thymeleaf!!");` を表示 |

### 4.3 メッセージ・バリデーション文言定義

#### `messages.properties`

| キー | 文言（デコード後） | 使用箇所 |
| :--- | :--- | :--- |
| `typeMismatch.int` | `{0}には数値を入力してください` | `LoginForm#userId` 等の `int` 型バインド失敗時 |
| `userId` | `ユーザーID` | エラーメッセージの項目名プレースホルダ `{0}` |
| `password` | `パスワード` | エラーメッセージの項目名プレースホルダ `{0}` |
| `message.sale` | `本日の お買い得品はキウイです` | SCR-003（`items/item_list.html`）の `#{message.sale}` |

#### `ValidationMessages.properties` およびカスタムアノテーション `@Login`

| キー / アノテーション | 文言（デコード後） | 適用項目 |
| :--- | :--- | :--- |
| `jakarta.validation.constraints.Max.message` | `{0}には{value}以下の値を入力してください` | `LoginForm#userId`（`value = 9999`） |
| `jakarta.validation.constraints.NotBlank.message` | `{0}は必須入力です。` | `LoginForm#password` |
| `jakarta.validation.constraints.Size.message` | `{0}は{max}文字以内で入力してください。` | `LoginForm#password`（`max = 16`） |
| `jakarta.validation.constraints.Pattern.message` | `{0}は半角英数字で入力してください。` | `LoginForm#password`（`^[a-zA-Z0-9]+$`） |
| `@Login`（`Login.java` デフォルト値） | `ユーザID、もしくはパスワードが間違っています。` | `LoginForm` クラス全体（`LoginValidator`） |

---

## 5. 各画面詳細仕様

### SCR-001: トップページ

- **テンプレート**: `templates/index.html`（共通レイアウト `layout.html` を `th:replace="~{layout :: layout(~{::body/content()})}"` で適用）
- **URL / Controller**: `GET /` → `IndexController#index`
- **Model / Session 属性**: `session.userId`（未ログイン時は空）
- **使用リソース**: `css/layout.css`（`layout.html` 経由）

| No | 項目名 | 種別 | バインド元 / 属性 | 備考 |
| :---: | :--- | :--- | :--- | :--- |
| 1 | 画面見出し | 固定テキスト | `トップページ` | `<div>` 要素 |
| 2 | ログイン中ユーザーID | 表示テキスト | `${session.userId}` | ログイン済みの場合は `1001` を表示 |
| 3 | ログインリンク | リンク | `href="login"` | SCR-002（`/shop/login`）へ遷移 |
| 4 | ログアウトリンク | リンク | `href="logout"` | `GET /shop/logout` 実行後、SCR-001 へリダイレクト |

---

### SCR-002: ログイン画面

- **テンプレート**: `templates/session/login.html`（共通レイアウトなし）
- **URL / Controller**:
  - 表示: `GET /login` → `SessionController#login`
  - 送信: `POST /login` → `SessionController#doLogin`
- **Model / Form**: `loginForm`（`LoginForm`：`GET /login` 時に未登録なら新規生成。バリデーションエラー後のリダイレクト時はフラッシュスコープから `loginForm` と `BindingResult` を復元）
- **フォーム送信先**: `POST /shop/login`（`action="/shop/login"`）

#### 表示・入力項目

| No | 項目名 | 種別 | HTML属性 / バインド | 必須 | 入力チェック仕様 |
| :---: | :--- | :--- | :--- | :---: | :--- |
| 1 | エラーメッセージ一覧 | リスト表示 | `${#fields.detailedErrors()}` | - | バリデーションエラー時に `<ul><li>` で全件表示 |
| 2 | 画面見出し | 固定テキスト | `ログイン` | - | `<div>` 要素 |
| 3 | ユーザID | テキスト入力 | `type="text"`, `th:field="*{userId}"` | 実質必須 | `int` 型変換（`typeMismatch.int`）、`@Max(9999)` |
| 4 | パスワード | パスワード入力 | `type="password"`, `th:field="*{password}"` | 必須 | `@NotBlank`、`@Size(max = 16)`、`@Pattern("^[a-zA-Z0-9]+$")` |
| 5 | ログインボタン | 送信ボタン | `type="submit"`, `value="ログイン"` | - | `POST /shop/login` を送信 |

#### 相関チェック・認証・遷移仕様

1. クラスレベル制約 `@Login`（`LoginValidator`）により、`userId == 1001` かつ `password.equals("abc123")` を満たすかを検証。
2. `result.hasErrors()` が `true` の場合、`BindingResult` と `loginForm` を `RedirectAttributes#addFlashAttribute` に格納して `redirect:/login`（PRG パターン）。
3. バリデーション通過後、`form.getUserId() == 1001` なら `session.setAttribute("userId", 1001)` を設定して `redirect:/`（SCR-001）へ遷移。それ以外は `session/login` を直接返却。

---

### SCR-003: 商品一覧画面

- **テンプレート**: `templates/items/item_list.html`（共通レイアウトなし）
- **URL / Controller**:
  - `GET /items/findAll` → `ItemController#showItemList`（全件取得）
  - `GET /items/findByPrice/{price}` → `ItemController#showItemListByPrice`（価格完全一致）
  - `GET /items/findByNameAndPrice/{name}/{price}` → `ItemController#showItemListfindByNameAndPrice`（商品名・価格一致）
  - `GET /items/findByNameLike/{name}` → `ItemController#showItemListByNameLike`（商品名部分一致 `"%"+name+"%"`）
- **Model 属性**: `items`（`List<Item>`）
- **使用リソース**: `css/style.css`（`table.item` に赤背景を適用）、`js/shop.js`（読み込み時にアラート表示）

| No | 項目名 | 種別 | バインド元 / 属性 | 備考 |
| :---: | :--- | :--- | :--- | :--- |
| 1 | 画面見出し | 固定テキスト | `商品一覧` / `お買い得品のお知らせ` | `<div>`・`<h2>` 要素 |
| 2 | お知らせメッセージ | プロパティ表示 | `#{message.sale}` | `messages.properties` から取得 |
| 3 | 商品番号（列） | テーブル列 | `${item.id}` | `th:each="item: ${items}"` で繰り返し |
| 4 | 商品名（列） | テーブル列 | `${item.name}` | 同上 |
| 5 | 価格（列） | テーブル列 | `${item.price}` | 同上 |

---

### SCR-004: 商品詳細画面

- **テンプレート**: `templates/items/item.html`（共通レイアウトなし）
- **URL / Controller**: `GET /items/getOne/{id}` → `ItemController#showItem`（`ItemRepository#getReferenceById(id)` を使用）
- **Model 属性**: `item`（`Item`）
- **使用リソース**: なし

| No | 項目名 | 種別 | バインド元 | 備考 |
| :---: | :--- | :--- | :--- | :--- |
| 1 | 画面見出し | 固定テキスト | `商品詳細` | `<div>` 要素 |
| 2 | 商品番号 | テーブル表示 | `${item.id}` | 2列テーブル（ラベル＋値） |
| 3 | 商品名 | テーブル表示 | `${item.name}` | 同上 |
| 4 | 価格 | テーブル表示 | `${item.price}` | 同上 |

---

### SCR-005: カテゴリ付き商品一覧画面

- **テンプレート**: `templates/items/item_category_list.html`（共通レイアウトなし）
- **URL / Controller**:
  - `GET /items/findItemAndCategory` → `ItemController#showItemAndCategoryList`（`repository.findAll()`）
  - `GET /items/searchWithNamedQuery/{id}` → `ItemController#searchWithNamedQuery`（`EntityManager` の NamedQuery `findByIdNamedQuery`）
  - `GET /items/searchWithQuery/{id}` → `ItemController#searchWithQuery`（`@Query` `findItemInnerJoin(id)`、戻り値 `Item` 単体）
- **Model 属性**: `items`（`List<Item>` または `searchWithQuery` の場合は単一 `Item`）
- **使用リソース**: なし

| No | 項目名 | 種別 | バインド元 | 備考 |
| :---: | :--- | :--- | :--- | :--- |
| 1 | 画面見出し | 固定テキスト | `商品一覧` | `<div>` 要素 |
| 2 | 商品番号（列） | テーブル列 | `${item.id}` | `th:each="item: ${items}"` |
| 3 | 商品名（列） | テーブル列 | `${item.name}` | 同上 |
| 4 | 価格（列） | テーブル列 | `${item.price}` | 同上 |
| 5 | カテゴリ（列） | テーブル列 | `${item.category.name}` | `Item#category`（`@ManyToOne`）の `name` を表示 |

---

### SCR-006: ページング付き商品一覧画面

- **テンプレート**: `templates/items/item_paging_list.html`（共通レイアウトなし）
- **URL / Controller**: `GET /items/findAllPaging`（クエリパラメータ例: `?page=0`, `?page=1`）→ `ItemPagingController#showItemPagingList`
- **Model 属性**:
  - `pages`（`Page<Item>`：現在ページ番号 `number`、総ページ数 `totalPages`、先頭判定 `first`、末尾判定 `last` 等を保持）
  - `items`（`List<Item>`：`pages.getContent()`）
- **使用リソース**: `css/style.css`（`.paging` クラスで中央揃え・横並びリンクを適用）

#### 一覧表示項目

| No | 項目名 | 種別 | バインド元 | 備考 |
| :---: | :--- | :--- | :--- | :--- |
| 1 | 画面見出し | 固定テキスト | `商品一覧` | `<div>` 要素 |
| 2 | 商品番号（列） | テーブル列 | `${item.id}` | 1ページあたり既定10件（`ShopConfig` 設定） |
| 3 | 商品名（列） | テーブル列 | `${item.name}` | 同上 |
| 4 | 価格（列） | テーブル列 | `${item.price}` | 同上 |
| 5 | カテゴリ（列） | テーブル列 | `${item.category.name}` | 関連 `Category` の名称を表示 |

#### ページングリンク仕様（`<ul class="paging">`）

| 要素 | 非活性（`<span>` 表示）条件 | 活性（`<a>` リンク）条件・遷移先 |
| :--- | :--- | :--- |
| 先頭リンク（`<<`） | `pages.first == true` | `not pages.first` のとき `@{${url}(page=0)}` |
| ページ番号（`1`〜`totalPages`） | `i == pages.number`（現在ページ） | `i != pages.number` のとき `@{${url}(page=${i})}`（`i` は `0`〜`pages.totalPages - 1`） |
| 末尾リンク（`>>`） | `pages.last == true` | `not pages.last` のとき `@{${url}(page=(${pages.totalPages}-1))}` |

---

### SCR-007: 商品新規登録画面

- **テンプレート**: `templates/items/create_input.html`（共通レイアウトなし）
- **URL / Controller**:
  - 表示: `GET /items/create/input` → `ItemController#createInput(Model)`（`CategoryRepository#findAll()` でカテゴリ一覧を取得）
  - 登録: `POST /items/create/complete` → `ItemController#createComplete(ItemForm)`
- **Model 属性**: `categories`（`List<Category>`：`CategoryRepository#findAll()` で取得）
- **フォーム送信先**: `th:action="@{/items/create/complete}"`（POST）
- **登録後遷移**:
  - 正常時: `Item` に `name`・`price`・取得した `Category` を設定して `save` 後、`redirect:/items/getOne/{item.id}`（SCR-004 へリダイレクト）
  - 異常時: `CategoryRepository#findById(form.getCategoryId())` でカテゴリが存在しない場合（`null`）は保存せず、`redirect:/items/create/input` で入力画面（SCR-007）へ戻る

| No | 項目名 | 種別 | HTML属性 | 入力チェック | 備考 |
| :---: | :--- | :--- | :--- | :--- | :--- |
| 1 | 画面見出し | 固定テキスト | `商品の新規登録` | - | `<div>` 要素 |
| 2 | 商品名 | テキスト入力 | `type="text"`, `name="name"` | なし | `ItemForm#name` にバインド |
| 3 | 価格 | 数値入力 | `type="number"`, `name="price"` | ブラウザ数値入力のみ | `ItemForm#price`（`int`）にバインド |
| 4 | カテゴリ | プルダウン（`<select>`） | `name="categoryId"`, `required` | HTML `required` 属性＋サーバー側で `CategoryRepository#findById` 存在確認（存在しない場合は入力画面へリダイレクト） | 先頭選択肢は `value=""`（`選んでください`）。`CategoryRepository#findAll()` の結果 `${categories}` を `value="${c.id}"` / 表示 `"${c.name}"` で展開し、`ItemForm#categoryId`（`Integer`）にバインド |
| 5 | 登録ボタン | 送信ボタン | `type="submit"`, `value="登録する"` | - | `Item` 新規生成・カテゴリ設定・`save` 後に詳細画面へ遷移 |

---

### SCR-008: 商品編集画面

- **テンプレート**: `templates/items/update_input.html`（共通レイアウトなし）
- **URL / Controller**:
  - 表示: `GET /items/update/input/{id}` → `ItemController#updateInput`（`getReferenceById(id)` で既存値を取得）
  - 更新: `POST /items/update/complete/{id}` → `ItemController#updateComplete(ItemForm, id)`
- **Model 属性**: `item`（`Item`）
- **フォーム送信先**: `th:action="@{/items/update/complete/}+${item.id}"`（POST）
- **更新後遷移**: `redirect:/items/getOne/{item.id}`（SCR-004 へリダイレクト）
- **仕様上の制約**: **カテゴリは変更できない仕様**です（編集画面にカテゴリの入力・選択項目はなく、`updateComplete` でも `name` と `price` のみを上書き保存し、既存の `category` は変更されません）。

| No | 項目名 | 種別 | HTML属性 / 初期値 | 入力チェック | 備考 |
| :---: | :--- | :--- | :--- | :--- | :--- |
| 1 | 画面見出し | 固定テキスト | `商品の編集` | - | `<div>` 要素 |
| 2 | 商品名 | テキスト入力 | `type="text"`, `name="name"`, `th:value="${item.name}"` | なし | 現在の商品名を初期表示 |
| 3 | 価格 | 数値入力 | `type="number"`, `name="price"`, `th:value="${item.price}"` | ブラウザ数値入力のみ | 現在の価格を初期表示 |
| 4 | 更新ボタン | 送信ボタン | `type="submit"`, `value="更新する"` | - | `name`・`price` のみを上書き保存後に詳細画面へ遷移（カテゴリは変更不可） |

---

### SCR-009: 商品削除画面

- **テンプレート**: `templates/items/delete_input.html`（共通レイアウトなし）
- **URL / Controller**:
  - 表示: `GET /items/delete/input` → `ItemController#deleteInput`
  - 削除: `POST /items/delete/complete` → `ItemController#deleteComplete(ItemForm)`
- **フォーム送信先**: `th:action="@{/items/delete/complete}"`（POST）
- **削除後遷移**: `redirect:/items/findAll`（SCR-003 へリダイレクト）

| No | 項目名 | 種別 | HTML属性 | 入力チェック | 備考 |
| :---: | :--- | :--- | :--- | :--- | :--- |
| 1 | 画面見出し | 固定テキスト | `商品の削除` | - | `<div>` 要素 |
| 2 | 商品番号 | テキスト入力 | `type="text"`, `name="id"` | なし | `ItemForm#id`（`int`）にバインド |
| 3 | 削除ボタン | 送信ボタン | `type="submit"`, `value="削除する"` | - | `repository.deleteById(form.getId())` 実行後に一覧画面へ遷移 |

---

## 6. 現行実装（As-Is）の特記事項・設計メモ

教材ベースで段階的に実装された構成のため、今後の独自開発・改修に向けて把握しておくべき現行仕様の特徴を以下にまとめます。

1. **共通レイアウトの適用範囲**: `layout.html`（ヘッダー・サイドバー・フッター）は現在 SCR-001（`index.html`）のみに適用されており、SCR-002〜SCR-009 は個別 HTML として実装されています。
2. **画面間ナビゲーション導線**: トップページ（SCR-001）にはログイン／ログアウトのリンクのみが存在し、商品一覧・詳細・CRUD・ページング各画面への導線リンクは未設置（URL 直接アクセス前提）です。
3. **パス指定方式の混在**:
   - `index.html`: 相対パス（`href="login"`, `href="logout"`）
   - `session/login.html`: コンテキストパスをハードコード（`action="/shop/login"`）
   - 商品 CRUD 画面（SCR-007〜SCR-009）: Thymeleaf のコンテキスト相対 URL 式（`th:action="@{...}"`）
4. **ページングリンクの `${url}` 参照**: `item_paging_list.html` では `th:href="@{${url}(page=...)}"` と記述されていますが、`ItemPagingController` 側では `model` に `url` を設定していないため、現在ページ URL に対するクエリパラメータ（`?page=...`）として解決される挙動になっています。
5. **商品登録時のカテゴリ設定（修正済み）と編集時の扱い**: 新規登録時のカテゴリ未設定問題は修正済みです。SCR-007（`createInput`）では `CategoryRepository#findAll()` で取得したカテゴリ一覧をプルダウン表示し、`createComplete` で `CategoryRepository#findById(form.getCategoryId())` により存在確認のうえ `Item#category` を設定して保存します（存在しないカテゴリの場合は入力画面へリダイレクト）。なお、商品編集（SCR-008）ではカテゴリは変更できない仕様であり、既存 DB に `category` が `null` のレコードが残っている場合は SCR-005 / SCR-006 の `${item.category.name}` 参照時にエラーになり得ます。
6. **入力バリデーションの範囲**: Bean Validation（`@Valid`）はログイン画面（SCR-002）のみに実装されており、商品登録・更新・削除（SCR-007〜SCR-009）には `@Valid` によるサーバーサイド入力検証は未実装です（SCR-007 の HTML `required` 属性および `CategoryRepository#findById` によるカテゴリ存在チェックのみ実装済み）。また、ログイン状態による商品画面へのアクセス制御（認可ガード）も未実装です。
7. **HTML テンプレート上の細部**:
   - 全画面の `<title>` が初期値 `Insert title here` のままです。
   - `templates/items/item.html`（SCR-004）は末尾の `</html>` 閉じタグが欠落しています。
   - SCR-003（`item_list.html`）は教材確認用の `shop.js`（`alert("Hello Thymeleaf!!");`）と赤背景スタイル（`table.item`）を読み込んでいます。
