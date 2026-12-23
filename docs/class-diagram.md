# クラス図

Spring Bootアプリケーションの主要クラスと、それらの依存関係を示します。

```mermaid
classDiagram
    direction LR

    class Item {
        <<Entity>>
        -Integer id
        -String name
        -Integer price
        -Category category
        +getId() Integer
        +setId(Integer) void
        +getName() String
        +setName(String) void
        +getPrice() Integer
        +setPrice(Integer) void
        +getCategory() Category
        +setCategory(Category) void
    }

    class Category {
        <<Entity>>
        -Integer id
        -String name
        -List~Item~ itemList
        +getId() Integer
        +setId(Integer) void
        +getName() String
        +setName(String) void
        +getItemList() List~Item~
        +setItemList(List~Item~) void
    }

    class ItemRepository {
        <<Repository>>
        <<interface>>
        +findByPrice(Integer) List~Item~
        +findByNameAndPrice(String, Integer) List~Item~
        +findByNameLike(String) List~Item~
        +findItemInnerJoin(Integer) Item
    }

    class JpaRepository {
        <<interface>>
    }

    class ItemController {
        <<Controller>>
        -ItemRepository repository
        -EntityManager entityManager
        +showItemList(Model) String
        +showItem(int, Model) String
        +createComplete(ItemForm) String
        +updateComplete(ItemForm, int) String
        +deleteComplete(ItemForm) String
        +searchWithNamedQuery(int, Model) String
        +searchWithQuery(int, Model) String
    }

    class ItemPagingController {
        <<Controller>>
        -ItemRepository repository
        +showItemPagingList(Model, Pageable) String
    }

    class SessionController {
        <<Controller>>
        +login(Model) String
        +doLogin(LoginForm, BindingResult, HttpSession, RedirectAttributes) String
        +logout(HttpSession) String
    }

    class IndexController {
        <<Controller>>
    }

    class ItemForm {
        -int id
        -String name
        -int price
        +getId() int
        +setId(int) void
        +getName() String
        +setName(String) void
        +getPrice() int
        +setPrice(int) void
    }

    class LoginForm {
        <<@Login>>
        -int userId
        -String password
        +getUserId() int
        +setUserId(int) void
        +getPassword() String
        +setPassword(String) void
    }

    class ShopConfig {
        <<Configuration>>
        +addArgumentResolvers(List~HandlerMethodArgumentResolver~) void
    }

    class AccessInfoInterceptor {
        <<Aspect>>
        +printMessage(JoinPoint) void
    }

    class SessionInterceptor {
        <<Aspect>>
        -HttpSession session
        +printMessage(JoinPoint) void
    }

    class LoginValidator {
        <<ConstraintValidator>>
        +isValid(Object, ConstraintValidatorContext) boolean
    }

    class Login {
        <<Annotation>>
    }

    Category "1" o-- "0..*" Item : itemList
    Item --> "0..1" Category : category
    ItemRepository --|> JpaRepository
    ItemRepository ..> Item : manages
    ItemController --> ItemRepository : repository
    ItemController ..> EntityManager : uses
    ItemController ..> ItemForm : binds
    ItemController ..> Item : creates / updates
    ItemPagingController --> ItemRepository : repository
    ItemPagingController ..> Item : reads
    SessionController ..> LoginForm : binds
    ShopConfig ..> HandlerMethodArgumentResolver : registers
    Login ..> LoginValidator : validated by
    LoginForm ..> Login : annotation
    SessionInterceptor ..> HttpSession : session check
    AccessInfoInterceptor ..> Controller : observes
```
