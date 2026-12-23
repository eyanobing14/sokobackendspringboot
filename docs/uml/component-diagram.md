# Diagramme de composants

```mermaid
flowchart LR
    subgraph Client["Frontend Soko (React / Vite — localhost:5173)"]
        UI[Pages et composants]
        API[apiClient Axios<br/>jeton Bearer]
        UI --> API
    end

    subgraph Backend["Backend Spring Boot (localhost:8080)"]
        CORS[SecurityConfig<br/>CORS + filtres]
        subgraph Web["Couche web — controllers"]
            AuthC[AuthController]
            UserC[UserController]
            CatC[CategoryController]
            ProdC[ProductController]
            CartC[CartController]
            AddrC[AddressController]
            OrdC[OrderController]
            RevC[ReviewController]
            AdminC[AdminController]
        end
        subgraph Sec["Sécurité"]
            CUS[CurrentUserService]
            TS[TokenService]
        end
        subgraph Svc["Services"]
            CatS[CategoryService]
            ProdS[ProductService / ProductServiceImpl]
            CartS[CartService]
        end
        subgraph Repo["Repositories Spring Data JPA"]
            R[User, Category, Product, ProductVariant,<br/>CartItem, Address, Order, OrderItem, Review]
        end
        Boot[AdminInitializer<br/>SwaggerConfig<br/>CategoryLoggingAspect]
    end

    DB[(PostgreSQL<br/>base soko)]
    Swagger[Swagger UI<br/>/swagger-ui/index.html]

    API -->|HTTP JSON| CORS
    CORS --> Web
    Web --> Sec
    Web --> Svc
    Svc --> Repo
    Web --> Repo
    Sec --> TS
    CUS --> R
    Repo -->|JDBC / Hibernate| DB
    Boot --> R
    Swagger -.-> Web
```

## Paquets

```mermaid
flowchart TB
    root[com.eyano.sokobackendspringboot]
    root --> controllers[controllers]
    root --> services[services]
    root --> repositories[repositories]
    root --> entities[entities]
    root --> dto[dto]
    root --> security[security]
    root --> config[config]
    root --> aspects[aspects]
    root --> exceptions[exceptions]

    controllers --> services
    controllers --> repositories
    controllers --> security
    controllers --> dto
    services --> repositories
    services --> entities
    services --> dto
    repositories --> entities
    security --> entities
    security --> repositories
    config --> entities
    config --> repositories
```

Dépendances entre couches : `controllers → services → repositories → entities`. La couche `security` est utilisée par les contrôleurs. `dto` sert aux échanges de produits et catégories. Aucun contrôleur n'accède directement à un repository sans passer par un service, sauf pour les lectures ou écritures simples (profil, adresses, commandes, avis, admin).
