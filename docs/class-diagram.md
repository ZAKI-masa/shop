# クラス図

`shop` アプリケーション（Spring Boot）の主要クラスと役割・関係を示します。  
関連資料: [かんたん全体図](./overview.md) / [画面設計書](./screen_design.md) / [シーケンス図集](./sequence_diagrams.md)

```mermaid
classDiagram
    direction LR

    class IndexController {
        <<Controller>>
        トップから商品一覧へ移動
    }

    class ItemController {
        <<Controller>>
        商品の一覧・詳細・登録・編集・削除
    }

    class SessionController {
        <<Controller>>
        ログイン・ログアウト
    }

    class ShopExceptionHandler {
        <<ControllerAdvice>>
        不正URL時の404案内
    }

    class ItemForm {
        <<Form>>
        商品入力値と入力チェック
    }

    class LoginForm {
        <<Form>>
        ログイン入力値と入力チェック
    }

    class Login {
        <<Annotation>>
        認証チェック定義
    }

    class LoginValidator {
        <<Validator>>
        IDとパスワード照合
    }

    class ItemRepository {
        <<Repository>>
        商品の検索・保存・削除
    }

    class CategoryRepository {
        <<Repository>>
        カテゴリの一覧取得・検索
    }

    class Item {
        <<Entity>>
        商品データ
    }

    class Category {
        <<Entity>>
        カテゴリデータ
    }

    class ShopConfig {
        <<Config>>
        ページング設定・ログイン制限登録
    }

    class LoginInterceptor {
        <<Interceptor>>
        未ログイン制限・キャッシュ無効化
    }

    class AccessInfoInterceptor {
        <<Aspect>>
        GETアクセスログ出力
    }

    ItemController --> ItemRepository : 商品を操作
    ItemController --> CategoryRepository : カテゴリを取得
    ItemController ..> ItemForm : 入力を受け取る
    ItemRepository --> Item : 管理
    CategoryRepository --> Category : 管理
    Item --> Category : 属する

    SessionController ..> LoginForm : 入力を受け取る
    LoginForm ..> Login : 制約を付与
    Login ..> LoginValidator : 検証を実行

    ShopConfig --> LoginInterceptor : 全画面へ登録
```

## パッケージ別の役割一覧

| パッケージ | クラス | 役割 |
| :--- | :--- | :--- |
| `controller` | `IndexController` | `/` へのアクセスを `/items` へリダイレクト |
| `controller` | `ItemController` | 商品の一覧検索・ページ分け・詳細・登録・編集・削除・商品なし 404 対応 |
| `controller` | `SessionController` | ログイン画面表示・認証処理・ログアウト処理 |
| `controller` | `ShopExceptionHandler` | URL パラメータの型不一致時に日本語 404 画面を返却 |
| `form` | `ItemForm` / `LoginForm` | 画面入力の受け皿と Bean Validation 定義 |
| `repository` | `ItemRepository` / `CategoryRepository` | SQLite（`items` / `categories`）へのデータアクセス |
| `entity` | `Item` / `Category` | テーブルと対応するエンティティ（多対一で関連付け） |
| `config` | `ShopConfig` | 1ページ10件の既定ページング設定と `LoginInterceptor` の登録 |
| `interceptor` | `LoginInterceptor` | 未ログイン時の `/login` リダイレクトとキャッシュ無効化ヘッダ付与 |
| `interceptor` | `AccessInfoInterceptor` | `@GetMapping` 実行前のアクセスログ出力 |
| `util` | `Login` / `LoginValidator` | ログイン認証用のカスタムバリデーション |
