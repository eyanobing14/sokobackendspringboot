# Diagramme de classes

## Entités JPA

```mermaid
classDiagram
    class User {
        +UUID id
        +String email
        +String password
        +String firstName
        +String lastName
        +String phoneNumber
        +String role
        +boolean verified
        +String verificationCode
        +getRoles() List~String~
        +getPhone() String
    }

    class Category {
        +UUID id
        +String name
        +String code
        +String description
    }

    class CategoryType {
        +UUID id
        +String name
        +String code
        +String description
    }

    class Product {
        +UUID id
        +String name
        +String description
        +BigDecimal price
        +String brand
        +boolean isNewArrival
        +String slug
        +Double rating
        +Date createdAt
        +Date updatedAt
        +getSlug() String
        +getRating() Double
    }

    class ProductVariant {
        +UUID id
        +String color
        +String size
        +Integer stockQuantity
        +BigDecimal price
        +getStock() Integer
        +getPrice() BigDecimal
    }

    class Resources {
        +UUID id
        +String name
        +String url
        +Boolean isPrimary
        +String type
    }

    class CartItem {
        +UUID id
        +int quantity
    }

    class Address {
        +UUID id
        +String street
        +String city
        +String state
        +String zipCode
        +String phoneNumber
        +String country
    }

    class Order {
        +UUID id
        +Date orderDate
        +BigDecimal totalAmount
        +String orderStatus
        +String paymentMethod
        +String shipmentTrackingNumber
        +Date expectedDeliveryDate
        +BigDecimal discount
    }

    class OrderItem {
        +UUID id
        +int quantity
        +BigDecimal price
    }

    class Review {
        +UUID id
        +int rating
        +String comment
        +Date createdAt
    }

    User "1" --> "0..*" Address : possède
    User "1" --> "0..*" CartItem : possède
    User "1" --> "0..*" Order : passe
    User "1" --> "0..*" Review : écrit
    Category "1" --> "0..*" CategoryType : contient
    Category "1" --> "0..*" Product : classe
    CategoryType "1" --> "0..*" Product : sous-classe
    Product "1" --> "0..*" ProductVariant : décline
    Product "1" --> "0..*" Resources : illustre
    Product "1" --> "0..*" Review : reçoit
    Product "1" --> "0..*" CartItem : est dans
    Product "1" --> "0..*" OrderItem : est commandé
    ProductVariant "1" --> "0..*" CartItem : est choisi
    ProductVariant "1" --> "0..*" OrderItem : est choisi
    Address "1" --> "0..*" Order : livre
    Order "1" *-- "1..*" OrderItem : contient
```

## Contrôleurs, services et sécurité

```mermaid
classDiagram
    direction LR

    class AuthController {
        +register(Map) ResponseEntity
        +login(Map) ResponseEntity
        +verify(Map) ResponseEntity
    }
    class UserController {
        +getProfile(HttpServletRequest) User
        +updateProfile(Map, HttpServletRequest) User
    }
    class CategoryController {
        +getAllCategories() ResponseEntity
        +getCategoryById(UUID) ResponseEntity
        +createCategory(CategoryDto, HttpServletRequest) ResponseEntity
        +updateCategory(CategoryDto, UUID, HttpServletRequest) ResponseEntity
        +deleteCategory(UUID, HttpServletRequest) ResponseEntity
    }
    class ProductController {
        +getAllProducts(UUID, UUID, String, String) List~Product~
        +searchProducts(String) List~Product~
        +getProduct(String) Product
        +createProduct(ProductDto, HttpServletRequest) ResponseEntity
        +updateProduct(UUID, ProductDto, HttpServletRequest) Product
        +deleteProduct(UUID, HttpServletRequest) ResponseEntity
    }
    class CartController {
        +getCart(HttpServletRequest) Map
        +addItem(Map, HttpServletRequest) Map
        +updateQuantity(UUID, Map, HttpServletRequest) Map
        +removeItem(UUID, HttpServletRequest) Map
        +clearCart(HttpServletRequest) ResponseEntity
    }
    class AddressController {
        +getAddresses(HttpServletRequest) List~Address~
        +createAddress(Map, HttpServletRequest) ResponseEntity
        +updateAddress(UUID, Map, HttpServletRequest) Address
        +deleteAddress(UUID, HttpServletRequest) ResponseEntity
    }
    class OrderController {
        +checkout(Map, HttpServletRequest) ResponseEntity
        +getOrders(HttpServletRequest) List~Order~
        +getOrder(UUID, HttpServletRequest) Order
    }
    class ReviewController {
        +getReviewsByProduct(UUID) List~Review~
        +getProductRating(UUID) Map
        +createReview(Map, HttpServletRequest) ResponseEntity
        +deleteReview(UUID, HttpServletRequest) ResponseEntity
    }
    class AdminController {
        +getUsers(HttpServletRequest) List~User~
        +getOrders(HttpServletRequest) List~Order~
        +getOrder(UUID, HttpServletRequest) Order
        +updateOrderStatus(UUID, Map, HttpServletRequest) Order
    }

    class CurrentUserService {
        +getUserId(HttpServletRequest) UUID
        +requireUser(HttpServletRequest) User
        +requireAdmin(HttpServletRequest) User
    }
    class TokenService {
        -byte[] secret
        +generateToken(User) String
        +getUserId(String) UUID
    }
    class SecurityConfig {
        +filterChain(HttpSecurity) SecurityFilterChain
        +corsConfigurationSource() CorsConfigurationSource
    }
    class AdminInitializer {
        +run(String...) void
    }
    class CategoryService {
        +getCategory(UUID) Category
        +getAllCategory() List~Category~
        +createCategory(CategoryDto) Category
        +updateCategory(CategoryDto, UUID) Category
        +deleteCategory(UUID) void
    }
    class ProductService {
        <<interface>>
        +addProduct(ProductDto) Product
        +getAllProducts() List~Product~
        +filterProducts(UUID, UUID, String, String) List~Product~
        +getProduct(String) Product
        +updateProduct(UUID, ProductDto) Product
        +deleteProduct(UUID) void
        +recalculateRating(UUID) void
    }
    class ProductServiceImpl
    class CartService {
        +getCart(UUID) Map
        +addItem(UUID, UUID, UUID, int) Map
        +updateQuantity(UUID, UUID, int) Map
        +removeItem(UUID, UUID) Map
        +clear(UUID) void
    }

    class UserRepository
    class CategoryRepository
    class ProductRepository
    class ProductVariantRepository
    class CartItemRepository
    class AddressRepository
    class OrderRepository
    class OrderItemRepository
    class ReviewRepository

    ProductServiceImpl ..|> ProductService
    ProductController --> ProductService
    CategoryController --> CategoryService
    CartController --> CartService
    OrderController --> CartService
    OrderController --> OrderRepository
    OrderController --> AddressRepository
    OrderController --> ProductRepository
    OrderController --> ProductVariantRepository
    ReviewController --> ReviewRepository
    ReviewController --> ProductRepository
    ReviewController --> ProductService
    AdminController --> UserRepository
    AdminController --> OrderRepository
    AdminController --> ProductVariantRepository
    AddressController --> AddressRepository
    UserController --> UserRepository
    AuthController --> UserRepository
    AuthController --> TokenService
    UserController --> CurrentUserService
    CartController --> CurrentUserService
    AddressController --> CurrentUserService
    OrderController --> CurrentUserService
    ReviewController --> CurrentUserService
    ProductController --> CurrentUserService
    CategoryController --> CurrentUserService
    AdminController --> CurrentUserService
    CurrentUserService --> TokenService
    CurrentUserService --> UserRepository
    AdminInitializer --> UserRepository
    ProductServiceImpl --> ProductRepository
    ProductServiceImpl --> CategoryService
    ProductServiceImpl --> ReviewRepository
    ProductServiceImpl --> CartItemRepository
    ProductServiceImpl --> OrderItemRepository
    CartService --> CartItemRepository
    CartService --> UserRepository
    CartService --> ProductRepository
    CartService --> ProductVariantRepository
    ProductServiceImpl --> ProductRepository
```
