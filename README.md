# Soko — Backend e-commerce

API backend de la boutique Soko. Elle gère les comptes, le catalogue, le panier, les adresses, les commandes et les avis. Les données sont stockées dans PostgreSQL.

Le backend est une **application Spring Boot unique**. Il utilise **Java 17**, **Spring Boot 3.4.5** et **Maven**.

---

## 1. Vue d’ensemble

| Élément | Choix technique |
|---|---|
| Langage | Java 17 |
| Framework | Spring Boot 3.4.5 |
| Build | Maven, avec Maven Wrapper fourni |
| API | Spring Web MVC, routes REST JSON |
| Base de données | PostgreSQL, base `soko` |
| Accès aux données | Spring Data JPA et Hibernate |
| Sécurité | Spring Security, jetons JWT signés en HS256 |
| Mots de passe | BCrypt |
| Validation | Jakarta Bean Validation |
| Documentation API | SpringDoc OpenAPI / Swagger UI |
| Tests | JUnit 5, Spring Boot Test et Spring Security Test |
| Port par défaut | `8080` |

---

## 2. Architecture

Le backend reçoit les appels HTTP du frontend, vérifie les données et les droits, applique les règles métier, puis lit ou met à jour PostgreSQL.

```mermaid
flowchart LR
    Client[Frontend Soko ou client HTTP] -->|HTTP JSON<br/>Bearer JWT| API[API Spring Boot<br/>port 8080]

    subgraph App[Application Soko]
        Controllers[Contrôleurs REST]
        Security[CurrentUserService<br/>contrôle JWT et rôle]
        Services[Services métier]
        Repositories[Repositories Spring Data]
        Entities[Entités JPA]
        Config[Configuration<br/>admin initial et Swagger]

        Controllers --> Security
        Controllers --> Services
        Controllers --> Repositories
        Services --> Repositories
        Repositories --> Entities
        Config --> Entities
    end

    API --> Controllers
    Repositories -->|JPA / Hibernate| DB[(PostgreSQL<br/>base soko)]
    Swagger[Swagger UI<br/>/swagger-ui/index.html] -.-> API
```

### Rôle des couches

| Couche | Dossier | Rôle |
|---|---|---|
| Contrôleurs | `controllers/` | Reçoit les requêtes HTTP et renvoie les réponses API. |
| Services | `services/` | Applique la logique du panier, des produits et des catégories. |
| Repositories | `repositories/` | Lit et écrit les entités dans PostgreSQL avec Spring Data JPA. |
| Entités | `entities/` | Décrit les données enregistrées avec JPA. |
| Sécurité | `security/` | Signe et vérifie les JWT, retrouve le compte courant et contrôle les droits. |
| Configuration | `config/` | Crée l’admin initial et configure Swagger. |
| DTO | `dto/` | Définit les données d’entrée et de sortie de certaines routes. |

---

## 3. Flux principaux

### 3.1 Inscription et connexion

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant API as API Soko
    participant Auth as AuthController
    participant User as UserRepository
    participant JWT as TokenService
    participant DB as PostgreSQL

    C->>API: POST /api/auth/register
    API->>Auth: Valide les données et crée le compte
    Auth->>DB: Enregistre le compte et le code de vérification
    DB-->>Auth: Compte créé
    Auth-->>C: 201 + code de vérification (développement)

    C->>API: POST /api/auth/verify
    API->>Auth: Vérifie le code
    Auth->>User: Charge et valide le compte
    Auth->>JWT: Signe un jeton JWT
    JWT-->>Auth: Jeton valable 7 jours
    Auth-->>C: Jeton et profil
```

La connexion utilise `POST /api/auth/login`. Le client envoie le JWT reçu dans l’en-tête `Authorization: Bearer <token>` pour les routes protégées.

### 3.2 Création d’une commande

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant API as API Soko
    participant Security as CurrentUserService
    participant Order as OrderController
    participant DB as PostgreSQL

    C->>API: POST /api/orders + Bearer JWT
    API->>Security: Vérifie le jeton et le compte
    Security-->>API: Utilisateur connecté
    API->>Order: Vérifie adresse, articles et stock
    Order->>DB: Lit les prix et le stock des variantes
    DB-->>Order: Données à jour
    Order->>Order: Calcule le total côté serveur
    Order->>DB: Crée la commande et ses lignes
    Order->>DB: Décrémente le stock et vide le panier
    Order-->>C: 201 + commande CONFIRMED
```

Le backend ne fait pas confiance au total envoyé par le client. Il calcule le montant à partir des prix en base. Une commande annulée remet les articles en stock.

---

## 4. Routes principales

Toutes les routes utilisent la base `http://localhost:8080`. Les routes marquées « connecté » demandent un JWT valide. Les routes d’administration demandent le rôle `ADMIN`.

| Domaine | Routes principales | Accès |
|---|---|---|
| Authentification | `POST /api/auth/register`, `/api/auth/login`, `/api/auth/verify` | Public |
| Profil | `GET /api/user/profile`, `PUT /api/user/profile` | Connecté |
| Catégories | `GET /api/category`, `GET /api/category/{id}` | Public |
| Gestion des catégories | `POST /api/category`, `PUT /api/category/{id}`, `DELETE /api/category/{id}` | Admin |
| Produits | `GET /api/products`, `GET /api/products/search`, `GET /api/product/{id}` | Public |
| Gestion des produits | `POST /api/products`, `PUT /api/products/{id}`, `DELETE /api/products/{id}` | Admin |
| Panier | `GET /api/cart`, `POST /api/cart/items`, `PUT /api/cart/items/{variantId}`, `DELETE /api/cart/items/{variantId}`, `DELETE /api/cart` | Connecté |
| Adresses | `GET /api/addresses`, `POST /api/addresses`, `PUT /api/addresses/{id}`, `DELETE /api/addresses/{id}` | Connecté |
| Commandes | `POST /api/orders`, `GET /api/orders`, `GET /api/orders/{id}` | Connecté |
| Avis | `GET /api/reviews/product/{productId}`, `GET /api/reviews/product/{productId}/rating` | Public |
| Gestion des avis | `POST /api/reviews`, `DELETE /api/reviews/{id}` | Connecté ; suppression par l’auteur ou un admin |
| Administration | `/api/admin/users`, `/api/admin/orders`, `/api/admin/orders/{id}`, `PUT /api/admin/orders/{id}/status` | Admin |

Les paramètres, champs JSON, codes de réponse et règles de chaque route sont dans [`docs/API.md`](docs/API.md).

### Statuts de commande

Les statuts utilisés par l’API sont `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED` et `CANCELLED`. La création d’une commande lui donne le statut `CONFIRMED`. L’annulation remet le stock des articles en commande.

---

## 5. Modèle de données

Les entités JPA représentent le catalogue, les comptes et les achats. Hibernate met le schéma à jour au démarrage avec `spring.jpa.hibernate.ddl-auto=update`.

```mermaid
erDiagram
    USERS ||--o{ ADDRESSES : possede
    USERS ||--o{ CART_ITEMS : remplit
    USERS ||--o{ ORDERS : passe
    USERS ||--o{ REVIEWS : redige

    CATEGORIES ||--o{ CATEGORY_TYPES : contient
    CATEGORIES ||--o{ PRODUCTS : "categoryType_id pointe vers"
    CATEGORY_TYPES ||--o{ PRODUCTS : "category_id pointe vers"
    PRODUCTS ||--o{ PRODUCT_VARIANTS : decline
    PRODUCTS ||--o{ PRODUCT_RESOURCES : illustre
    PRODUCTS ||--o{ CART_ITEMS : apparait
    PRODUCTS ||--o{ ORDER_ITEMS : commande
    PRODUCTS ||--o{ REVIEWS : recoit
    PRODUCT_VARIANTS ||--o{ CART_ITEMS : selectionne
    PRODUCT_VARIANTS |o--o{ ORDER_ITEMS : selectionne
    ADDRESSES |o--o{ ORDERS : livraison
    ORDERS ||--|{ ORDER_ITEMS : contient

    USERS {
        uuid id PK
        string email UK
        string password
        string first_name
        string last_name
        string phone_number
        string role
        boolean verified
    }
    CATEGORIES {
        uuid id PK
        string name
        string code
        string description
    }
    CATEGORY_TYPES {
        uuid id PK
        uuid category_id FK
        string name
        string code
    }
    PRODUCTS {
        uuid id PK
        uuid categoryType_id FK
        uuid category_id FK
        string name
        string slug
        numeric price
        string brand
        numeric rating
    }
    PRODUCT_VARIANTS {
        uuid id PK
        uuid product_id FK
        string color
        string size
        int stock_quantity
        numeric price
    }
    PRODUCT_RESOURCES {
        uuid id PK
        uuid product_id FK
        string url
        string type
        boolean is_primary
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
        string zip_code
        string country
    }
    ORDERS {
        uuid id PK
        uuid user_id FK
        uuid address_id FK
        numeric total_amount
        string order_status
        string payment_method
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
    }
```

Dans `Product.java`, les noms des clés étrangères peuvent sembler inversés : `categoryType_id` référence `Category`, tandis que `category_id` référence `CategoryType`. Le diagramme reprend les noms définis par les annotations `@JoinColumn`. La table `category_type` possède aussi sa propre colonne `category_id`, qui référence `Category`. Les associations `Order.address` (`address_id`) et `OrderItem.variant` (`product_variant_id`) sont facultatives ; le diagramme indique donc zéro ou une adresse par commande et zéro ou une variante par ligne de commande. La base impose une unicité sur le couple utilisateur et variante dans `cart_items`. Les diagrammes UML détaillés sont dans [`docs/uml/`](docs/uml/README.md).

---

## 6. Sécurité

- Le serveur signe les JWT avec **HMAC-SHA256**. Un jeton expire après **7 jours**.
- `CurrentUserService` valide le jeton et retrouve l’utilisateur à partir de son identifiant.
- Les contrôleurs vérifient l’accès connecté ou admin. Les inscriptions publiques ne donnent jamais le rôle `ADMIN`.
- Les mots de passe sont hachés avec BCrypt.
- Les comptes ne voient et ne modifient que leurs adresses, panier et commandes.
- Le total des commandes et la disponibilité du stock sont vérifiés par le serveur.
- Le contrôle d’origine web (CORS) autorise actuellement les adresses locales Vite `http://localhost:5173` et `http://127.0.0.1:5173`.

> **À configurer avant toute mise en production :** définissez `SOKO_JWT_SECRET`, changez les identifiants admin par défaut, retirez le code de vérification de test `123456` et configurez CORS pour le domaine du frontend. Les détails et autres limites sont dans [`docs/SECURITY.md`](docs/SECURITY.md).

---

## 7. Configuration

Le fichier `src/main/resources/application.properties` configure la connexion PostgreSQL et le port. Les valeurs ci-dessous sont les valeurs par défaut du projet.

| Variable | Utilité | Valeur par défaut |
|---|---|---|
| `DB_USERNAME` | Utilisateur PostgreSQL | `postgres` |
| `DB_PASSWORD` | Mot de passe PostgreSQL | `1234` |
| `SOKO_JWT_SECRET` | Secret de signature JWT, au moins 32 caractères | Secret aléatoire au démarrage si absent |
| `SOKO_ADMIN_EMAIL` | Adresse du compte admin initial | `admin@soko.local` |
| `SOKO_ADMIN_PASSWORD` | Mot de passe du compte admin initial | `Admin1234!` |

L’adresse JDBC est actuellement `jdbc:postgresql://localhost:5432/soko`. Pour une autre base, modifiez `spring.datasource.url` dans `application.properties`.

Si `SOKO_JWT_SECRET` n’est pas défini, le serveur crée un secret aléatoire. Les jetons en cours ne sont alors plus valides après un redémarrage. Un secret fourni de moins de 32 caractères empêche le serveur de démarrer.

Au premier démarrage, `AdminInitializer` crée un compte admin si aucun admin n’existe. Si l’adresse configurée correspond déjà à un compte, ce compte reçoit le rôle `ADMIN`.

---

## 8. Démarrage

### Prérequis

- Java 17
- PostgreSQL installé et en cours d’exécution
- Une base PostgreSQL nommée `soko`

Le dépôt fournit le Maven Wrapper. Une installation Maven séparée n’est pas nécessaire.

### Lancer l’application

Depuis Git Bash ou un terminal Unix :

```bash
export SOKO_JWT_SECRET="une-cle-aleatoire-de-32-caracteres-minimum"
./mvnw spring-boot:run
```

Depuis PowerShell :

```powershell
$env:SOKO_JWT_SECRET = "une-cle-aleatoire-de-32-caracteres-minimum"
.\mvnw.cmd spring-boot:run
```

Le serveur démarre sur `http://localhost:8080`.

### Compiler et tester

```bash
./mvnw clean package
./mvnw test
```

Le test de contexte `SokobackendspringbootApplicationTests` a besoin que PostgreSQL soit disponible. Les autres tests utilisent principalement des objets simulés.

---

## 9. Documentation interactive

- **Swagger UI :** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **Spécification OpenAPI :** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- **Liste détaillée des routes :** [docs/API.md](docs/API.md)
- **Sécurité et limites connues :** [docs/SECURITY.md](docs/SECURITY.md)
- **Diagrammes UML :** [docs/uml/README.md](docs/uml/README.md)

Les pages Swagger et `/test` sont publiques dans cette configuration.

---

## 10. Structure du projet

```text
sokobackendspringboot/
├── pom.xml
├── mvnw, mvnw.cmd
├── README.md
├── docs/
│   ├── API.md
│   ├── SECURITY.md
│   └── uml/                       # Diagrammes Mermaid
└── src/
    ├── main/java/com/eyano/sokobackendspringboot/
    │   ├── aspects/               # Journalisation
    │   ├── config/                # Admin initial, Swagger
    │   ├── controllers/           # Routes REST
    │   ├── dto/                   # Objets d’entrée et de sortie
    │   ├── entities/              # Entités JPA
    │   ├── exceptions/            # Exceptions métier
    │   ├── repositories/          # Accès PostgreSQL
    │   ├── security/              # JWT et contrôle des accès
    │   └── services/              # Logique métier
    ├── main/resources/
    │   └── application.properties
    └── test/java/                 # Tests JUnit
```
