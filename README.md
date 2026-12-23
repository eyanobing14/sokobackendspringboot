# Soko — Backend Spring Boot

Backend de l'application e-commerce Soko. Il gère les comptes, le catalogue, le panier, les adresses, les commandes et les avis. Les données sont stockées dans PostgreSQL.

## Prérequis

- Java 17
- PostgreSQL (base `soko`)
- Maven (ou le wrapper `mvnw` fourni)

## Configuration

Le fichier `src/main/resources/application.properties` lit les valeurs sensibles dans des variables d'environnement.

| Variable | Rôle | Valeur par défaut |
| --- | --- | --- |
| `DB_USERNAME` | Utilisateur PostgreSQL | `postgres` |
| `DB_PASSWORD` | Mot de passe PostgreSQL | `1234` |
| `SOKO_JWT_SECRET` | Clé de signature des jetons (32 caractères minimum) | généré au hasard |
| `SOKO_ADMIN_EMAIL` | Email du compte admin initial | `admin@soko.local` |
| `SOKO_ADMIN_PASSWORD` | Mot de passe du compte admin initial | `Admin1234!` |

Si `SOKO_JWT_SECRET` n'est pas défini, le serveur génère une clé au hasard et affiche un avertissement. Dans ce cas, tous les jetons sont invalidés à chaque redémarrage. En production, définissez toujours `SOKO_JWT_SECRET` et un mot de passe admin fort.

Le compte admin est créé au démarrage seulement s'il n'existe aucun utilisateur avec le rôle `ADMIN`.

## Lancer le projet

```bash
# Définir le secret (Git Bash)
export SOKO_JWT_SECRET="une-cle-longue-et-aleatoire-de-32-caracteres-minimum"

# Lancer le serveur
./mvnw spring-boot:run
```

Le serveur écoute sur `http://localhost:8080`. La documentation interactive est sur `http://localhost:8080/swagger-ui/index.html`.

## Tests

```bash
./mvnw test
```

Les tests unitaires (`TokenServiceTest`, `CurrentUserServiceTest`, `OrderControllerTest`, `CartServiceTest`, `AdminAccessTest`) utilisent des mocks et n'ont pas besoin de la base. Le test `SokobackendspringbootApplicationTests` démarre le contexte et a besoin que PostgreSQL tourne.

## Documentation

- [docs/API.md](docs/API.md) : toutes les routes HTTP et leurs réponses.
- [docs/SECURITY.md](docs/SECURITY.md) : rôles, jetons, secrets et règles de sécurité.

## Structure

- `controllers/` : routes REST (auth, utilisateur, catégories, produits, panier, adresses, commandes, avis, admin).
- `entities/` : tables JPA (User, Category, Product, ProductVariant, Resources, CartItem, Address, Order, OrderItem, Review).
- `repositories/` : accès aux données.
- `services/` : logique métier (produits, catégories, panier).
- `security/` : jeton JWT signé, lecture de l'utilisateur connecté, configuration CORS.
- `config/` : création du compte admin initial, Swagger.
