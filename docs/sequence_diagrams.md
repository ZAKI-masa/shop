# shop アプリケーション シーケンス図集

本ドキュメントは `shop` アプリケーション（Spring Boot + Spring Data JPA + Thymeleaf + SQLite）の既存実装に基づく主要処理のシーケンス図をまとめたものです。

- **ベースURL**: `http://localhost:7777/shop`（`server.servlet.context-path=/shop`）
- **データベース**: SQLite（`items` テーブル / `categories` テーブル）

---

## 目次

1. [共通横断処理（AOP インターセプター）](#1-共通横断処理aop-インターセプター)
2. [ログイン・バリデーション・ログアウト（セッション管理）](#2-ログインバリデーションログアウトセッション管理)
3. [商品一覧・詳細・各種検索](#3-商品一覧詳細各種検索)
4. [商品登録・更新・削除（CRUD）](#4-商品登録更新削除crud)
5. [商品一覧ページング](#5-商品一覧ページング)

---

## 1. 共通横断処理（AOP インターセプター）

`jp.co.xyz.shop.controller` 配下のすべてのコントローラメソッドに対して、HTTP メソッドのアノテーションに応じた `@Before` アドバイスが実行されます。

- **`AccessInfoInterceptor`**: `@GetMapping` が付いたメソッド実行前に `HttpSession` から `userId` を取得し、クラス名・メソッド名とともに `LogFactory`（INFOログ）へ出力します。
- **`SessionInterceptor`**: `@PostMapping` が付いたメソッド実行前に `HttpSession` から `userId` を取得し、標準出力（`System.out.println`）へ出力します。

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant MVC as DispatcherServlet / Spring AOP
    participant AccessAOP as AccessInfoInterceptor
    participant SessionAOP as SessionInterceptor
    participant Session as HttpSession
    participant Ctrl as 各Controller
    participant View as Thymeleaf View

    alt GET リクエスト（@GetMapping 対象）
        User->>MVC: GET /shop/...
        MVC->>AccessAOP: @Before printLog(JoinPoint)
        AccessAOP->>Session: getAttribute("userId")
        Session-->>AccessAOP: userId (Integer / null)
        AccessAOP->>AccessAOP: log.info("ユーザID:.../クラス名:.../メソッド名:...")
        AccessAOP-->>MVC: 処理継続
        MVC->>Ctrl: 対象メソッド実行
        Ctrl-->>MVC: テンプレート名 or リダイレクト先
    else POST リクエスト（@PostMapping 対象）
        User->>MVC: POST /shop/...
        MVC->>SessionAOP: @Before printMessage(JoinPoint)
        SessionAOP->>Session: getAttribute("userId")
        Session-->>SessionAOP: userId (Integer / null)
        SessionAOP->>SessionAOP: System.out.println(userId)
        SessionAOP-->>MVC: 処理継続
        MVC->>Ctrl: 対象メソッド実行
        Ctrl-->>MVC: テンプレート名 or リダイレクト先
    end

    MVC->>View: 画面レンダリング（リダイレクト時は 302 返却）
    View-->>User: HTML レスポンス / 302 Redirect
```

---

## 2. ログイン・バリデーション・ログアウト（セッション管理）

対象クラス:
- `SessionController` / `IndexController`
- `LoginForm` / `@Login` / `LoginValidator`
- `AccessInfoInterceptor` / `SessionInterceptor`

バリデーションエラー時は **PRG（Post-Redirect-Get）パターン** により、`BindingResult` と `LoginForm` をフラッシュスコープ（`RedirectAttributes`）へ引き継いで `/shop/login` へリダイレクトします。

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant AccessAOP as AccessInfoInterceptor
    participant Validator as Bean Validation / LoginValidator
    participant SessionAOP as SessionInterceptor
    participant SessionCtrl as SessionController
    participant IndexCtrl as IndexController
    participant Session as HttpSession / FlashScope
    participant View as Thymeleaf View

    Note over User,View: 1. ログイン画面表示
    User->>AccessAOP: GET /shop/login
    AccessAOP->>SessionCtrl: login(Model)
    alt Model に loginForm が未登録（初回アクセス時）
        SessionCtrl->>SessionCtrl: model.addAttribute("loginForm", new LoginForm())
    else FlashScope から引き継ぎ済み（リダイレクト後）
        SessionCtrl->>SessionCtrl: 引き継いだ loginForm とエラー情報を維持
    end
    SessionCtrl->>View: "session/login"
    View-->>User: ログイン画面 HTML（エラーがあれば一覧表示）

    Note over User,View: 2. ログイン送信（入力チェック・認証）
    User->>Validator: POST /shop/login (userId, password)
    Note right of Validator: 引数バインド & @Valid 検証<br/>フィールド: userId(@Max 9999), password(@NotBlank, @Size max=16, @Pattern 英数字)<br/>クラス(@Login): userId==1001 && password=="abc123"
    Validator->>SessionAOP: @Before printMessage(JoinPoint)
    SessionAOP->>Session: getAttribute("userId")
    Session-->>SessionAOP: userId (Integer / null)
    SessionAOP->>SessionCtrl: doLogin(LoginForm, BindingResult, HttpSession, RedirectAttributes)

    alt バリデーションエラーあり (result.hasErrors() == true)
        SessionCtrl->>Session: addFlashAttribute(BindingResult, loginForm)
        SessionCtrl-->>User: 302 Redirect /shop/login
        User->>AccessAOP: GET /shop/login（FlashScope を自動復元）
        AccessAOP->>SessionCtrl: login(Model)
        SessionCtrl->>View: "session/login"
        View-->>User: エラーメッセージ付きログイン画面
    else バリデーション成功 & form.getUserId() == 1001
        SessionCtrl->>Session: setAttribute("userId", 1001)
        SessionCtrl-->>User: 302 Redirect /shop/
        User->>AccessAOP: GET /shop/
        AccessAOP->>IndexCtrl: index()
        IndexCtrl->>View: "index"
        View-->>User: トップ画面 HTML
    else バリデーション成功 & userId != 1001（フォールバック分岐）
        SessionCtrl->>View: "session/login"
        View-->>User: ログイン画面 HTML
    end

    Note over User,View: 3. ログアウト
    User->>AccessAOP: GET /shop/logout
    AccessAOP->>SessionCtrl: logout(HttpSession)
    SessionCtrl->>Session: invalidate()
    SessionCtrl-->>User: 302 Redirect /shop/
    User->>AccessAOP: GET /shop/
    AccessAOP->>IndexCtrl: index()
    IndexCtrl->>View: "index"
    View-->>User: トップ画面 HTML
```

---

## 3. 商品一覧・詳細・各種検索

対象クラス:
- `ItemController`
- `ItemRepository`（Spring Data JPA / `@Query`）
- `EntityManager`（`@NamedQuery`）
- `Item` / `Category`

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant AccessAOP as AccessInfoInterceptor
    participant ItemCtrl as ItemController
    participant Repo as ItemRepository
    participant EM as EntityManager
    participant DB as SQLite (items / categories)
    participant View as Thymeleaf View

    alt 全件一覧取得
        User->>AccessAOP: GET /shop/items/findAll
        AccessAOP->>ItemCtrl: showItemList(Model)
        ItemCtrl->>Repo: findAll()
        Repo->>DB: SELECT * FROM items
        DB-->>Repo: Item リスト
        Repo-->>ItemCtrl: Item リスト
        ItemCtrl->>View: "items/item_list" (model: items)
        View-->>User: 商品一覧 HTML
    else 1件詳細取得
        User->>AccessAOP: GET /shop/items/getOne/{id}
        AccessAOP->>ItemCtrl: showItem(id, Model)
        ItemCtrl->>Repo: getReferenceById(id)
        Repo-->>ItemCtrl: Item プロキシ（View 参照時に SELECT 発行）
        ItemCtrl->>View: "items/item" (model: item)
        View->>DB: SELECT * FROM items WHERE id = ?
        DB-->>View: Item データ
        View-->>User: 商品詳細 HTML
    else 条件検索（価格 / 商品名+価格 / 部分一致）
        User->>AccessAOP: GET /shop/items/findByPrice/{price}<br/>or /findByNameAndPrice/{name}/{price}<br/>or /findByNameLike/{name}
        AccessAOP->>ItemCtrl: 該当検索メソッド実行
        ItemCtrl->>Repo: findByPrice / findByNameAndPrice / findByNameLike("%name%")
        Repo->>DB: 条件付き SELECT クエリ
        DB-->>Repo: Item リスト
        Repo-->>ItemCtrl: Item リスト
        ItemCtrl->>View: "items/item_list" (model: items)
        View-->>User: 検索結果一覧 HTML
    else 商品＋カテゴリ一覧（@ManyToOne 関連取得）
        User->>AccessAOP: GET /shop/items/findItemAndCategory
        AccessAOP->>ItemCtrl: showItemAndCategoryList(Model)
        ItemCtrl->>Repo: findAll()
        Repo->>DB: SELECT items (+ 関連 categories)
        DB-->>Repo: Item リスト
        Repo-->>ItemCtrl: Item リスト
        ItemCtrl->>View: "items/item_category_list" (model: items)
        View-->>User: カテゴリ付き商品一覧 HTML
    else NamedQuery 検索（EntityManager 直接利用）
        User->>AccessAOP: GET /shop/items/searchWithNamedQuery/{id}
        AccessAOP->>ItemCtrl: searchWithNamedQuery(id, Model)
        ItemCtrl->>EM: createNamedQuery("findByIdNamedQuery")
        ItemCtrl->>EM: setParameter("id", id) / getResultList()
        EM->>DB: SELECT i FROM Item i WHERE i.id = :id
        DB-->>EM: Item リスト
        EM-->>ItemCtrl: Item リスト
        ItemCtrl->>View: "items/item_category_list" (model: items)
        View-->>User: 検索結果 HTML
    else JPQL INNER JOIN 検索（@Query）
        User->>AccessAOP: GET /shop/items/searchWithQuery/{id}
        AccessAOP->>ItemCtrl: searchWithQuery(id, Model)
        ItemCtrl->>Repo: findItemInnerJoin(id)
        Repo->>DB: SELECT i FROM Item i INNER JOIN i.category c WHERE i.id = :id
        DB-->>Repo: Item
        Repo-->>ItemCtrl: Item
        ItemCtrl->>View: "items/item_category_list" (model: items)
        View-->>User: 検索結果 HTML
    end
```

---

## 4. 商品登録・更新・削除（CRUD）

対象クラス:
- `ItemController` / `ItemForm` / `Item`
- `ItemRepository`
- `AccessInfoInterceptor` / `SessionInterceptor`

登録・更新・削除はいずれも **入力画面表示（GET）→ 永続化処理（POST）→ リダイレクト（302）→ 結果画面表示（GET）** の PRG パターンで構成されています。

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant AccessAOP as AccessInfoInterceptor
    participant SessionAOP as SessionInterceptor
    participant ItemCtrl as ItemController
    participant Repo as ItemRepository
    participant DB as SQLite (items)
    participant View as Thymeleaf View

    Note over User,View: 1. 商品の新規登録
    User->>AccessAOP: GET /shop/items/create/input
    AccessAOP->>ItemCtrl: createInput()
    ItemCtrl->>View: "items/create_input"
    View-->>User: 新規登録フォーム HTML

    User->>SessionAOP: POST /shop/items/create/complete (name, price)
    SessionAOP->>ItemCtrl: createComplete(ItemForm)
    ItemCtrl->>ItemCtrl: new Item() に name, price を設定
    ItemCtrl->>Repo: save(item)
    Repo->>DB: INSERT INTO items (name, price, ...)
    DB-->>Repo: 生成された ID を含む Item
    Repo-->>ItemCtrl: 保存完了
    ItemCtrl-->>User: 302 Redirect /shop/items/getOne/{item.id}
    User->>AccessAOP: GET /shop/items/getOne/{id}
    AccessAOP->>ItemCtrl: showItem(id, Model)
    ItemCtrl->>View: "items/item"
    View-->>User: 登録した商品の詳細画面 HTML

    Note over User,View: 2. 商品の更新
    User->>AccessAOP: GET /shop/items/update/input/{id}
    AccessAOP->>ItemCtrl: updateInput(id, Model)
    ItemCtrl->>Repo: getReferenceById(id)
    Repo-->>ItemCtrl: Item
    ItemCtrl->>View: "items/update_input" (model: item)
    View-->>User: 既存値入り編集フォーム HTML

    User->>SessionAOP: POST /shop/items/update/complete/{id} (name, price)
    SessionAOP->>ItemCtrl: updateComplete(ItemForm, id)
    ItemCtrl->>Repo: getReferenceById(id)
    Repo->>DB: SELECT * FROM items WHERE id = ?
    DB-->>Repo: 対象 Item
    ItemCtrl->>ItemCtrl: item.setName() / item.setPrice()
    ItemCtrl->>Repo: save(item)
    Repo->>DB: UPDATE items SET name = ?, price = ? WHERE id = ?
    DB-->>Repo: 更新完了
    ItemCtrl-->>User: 302 Redirect /shop/items/getOne/{item.id}
    User->>AccessAOP: GET /shop/items/getOne/{id}
    AccessAOP->>ItemCtrl: showItem(id, Model)
    ItemCtrl->>View: "items/item"
    View-->>User: 更新後の商品詳細画面 HTML

    Note over User,View: 3. 商品の削除
    User->>AccessAOP: GET /shop/items/delete/input
    AccessAOP->>ItemCtrl: deleteInput()
    ItemCtrl->>View: "items/delete_input"
    View-->>User: 削除フォーム HTML

    User->>SessionAOP: POST /shop/items/delete/complete (id)
    SessionAOP->>ItemCtrl: deleteComplete(ItemForm)
    ItemCtrl->>Repo: deleteById(form.getId())
    Repo->>DB: DELETE FROM items WHERE id = ?
    DB-->>Repo: 削除完了
    ItemCtrl-->>User: 302 Redirect /shop/items/findAll
    User->>AccessAOP: GET /shop/items/findAll
    AccessAOP->>ItemCtrl: showItemList(Model)
    ItemCtrl->>Repo: findAll()
    Repo->>DB: SELECT * FROM items
    DB-->>Repo: Item リスト
    Repo-->>ItemCtrl: Item リスト
    ItemCtrl->>View: "items/item_list"
    View-->>User: 削除後の商品一覧 HTML
```

---

## 5. 商品一覧ページング

対象クラス:
- `ShopConfig`（`PageableHandlerMethodArgumentResolver` にデフォルト `PageRequest.of(0, 10)` を設定）
- `ItemPagingController`
- `ItemRepository`
- `AccessInfoInterceptor`

```mermaid
sequenceDiagram
    actor User as ブラウザ
    participant Resolver as PageableHandlerMethodArgumentResolver<br/>(ShopConfig 設定)
    participant AccessAOP as AccessInfoInterceptor
    participant PagingCtrl as ItemPagingController
    participant Repo as ItemRepository
    participant DB as SQLite (items / categories)
    participant View as Thymeleaf (item_paging_list.html)

    User->>Resolver: GET /shop/items/findAllPaging（または ?page=1 など）
    alt page / size パラメータ指定なし
        Resolver->>Resolver: fallbackPageable を適用 (page=0, size=10)
    else page パラメータ指定あり (例: ?page=1)
        Resolver->>Resolver: 指定ページ番号・デフォルト件数(10)で Pageable 生成
    end

    Resolver->>AccessAOP: @Before printLog(JoinPoint)
    AccessAOP->>PagingCtrl: showItemPagingList(Model, Pageable)
    PagingCtrl->>Repo: findAll(pageable)
    Repo->>DB: SELECT * FROM items LIMIT 10 OFFSET (page * 10)
    DB-->>Repo: 対象ページのレコード
    Repo->>DB: SELECT COUNT(*) FROM items（総件数・総ページ数算出）
    DB-->>Repo: 総件数
    Repo-->>PagingCtrl: Pageオブジェクト (pages)

    PagingCtrl->>PagingCtrl: items = pages.getContent()
    PagingCtrl->>PagingCtrl: model.addAttribute("pages", pages)<br/>model.addAttribute("items", items)
    PagingCtrl->>View: "items/item_paging_list"
    Note right of View: 各商品の item.id, name, price,<br/>item.category.name と<br/>ページリンク (先頭 / ページ番号 / 末尾) を描画
    View-->>User: ページング付き商品一覧 HTML
```
