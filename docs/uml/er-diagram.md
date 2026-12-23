# Modèle relationnel (base `soko`)

```mermaid
erDiagram
    USERS {
        uuid id PK
        string email UK
        string password
        string first_name
        string last_name
        string phone_number
        string role
        boolean verified
        string verification_code
    }

    CATEGORIES {
        uuid id PK
        string name
        string code
        string description
    }

    CATEGORY_TYPE {
        uuid id PK
        string name
        string code
        string description
        uuid category_id FK
    }

    PRODUCTS {
        uuid id PK
        string name
        string description
        numeric price
        string brand
        boolean is_new_arrival
        string slug
        double rating
        timestamp created_at
        timestamp updated_at
        uuid category_id FK
        uuid category_type_id FK
    }

    PRODUCT_VARIANT {
        uuid id PK
        string color
        string size
        int stock_quantity
        numeric price
        uuid product_id FK
    }

    PRODUCT_RESOURCES {
        uuid id PK
        string name
        string url
        boolean is_primary
        string type
        uuid product_id FK
    }

    CART_ITEMS {
        uuid id PK
        uuid user_id FK
        uuid product_id FK
        uuid product_variant_id FK
        int quantity
    }

    ADDRESSES {
        uuid id PK
        uuid user_id FK
        string street
        string city
        string state
        string zip_code
        string phone_number
        string country
    }

    ORDERS {
        uuid id PK
        uuid user_id FK
        uuid address_id FK
        timestamp order_date
        numeric total_amount
        string order_status
        string payment_method
        string shipment_tracking_number
        timestamp expected_delivery_date
        numeric discount
    }

    ORDER_ITEMS {
        uuid id PK
        uuid order_id FK
        uuid product_id FK
        uuid product_variant_id FK
        int quantity
        numeric price
    }

    REVIEWS {
        uuid id PK
        uuid user_id FK
        uuid product_id FK
        int rating
        string comment
        timestamp created_at
    }

    USERS ||--o{ ADDRESSES : "possède"
    USERS ||--o{ CART_ITEMS : "remplit"
    USERS ||--o{ ORDERS : "passe"
    USERS ||--o{ REVIEWS : "rédige"
    CATEGORIES ||--o{ CATEGORY_TYPE : "contient"
    CATEGORIES ||--o{ PRODUCTS : "classe"
    CATEGORY_TYPE ||--o{ PRODUCTS : "sous-classe"
    PRODUCTS ||--o{ PRODUCT_VARIANT : "décline"
    PRODUCTS ||--o{ PRODUCT_RESOURCES : "illustre"
    PRODUCTS ||--o{ CART_ITEMS : "est dans"
    PRODUCTS ||--o{ ORDER_ITEMS : "est commandé"
    PRODUCTS ||--o{ REVIEWS : "reçoit"
    PRODUCT_VARIANT ||--o{ CART_ITEMS : "choisit"
    PRODUCT_VARIANT ||--o{ ORDER_ITEMS : "choisit"
    ADDRESSES ||--o{ ORDERS : "livre"
    ORDERS ||--|{ ORDER_ITEMS : "contient"
```

Contrainte supplémentaire : `cart_items` a une contrainte d'unicité sur (`user_id`, `product_variant_id`).
