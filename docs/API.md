# API du backend Soko

Adresse de base : `http://localhost:8080`

Authentification : en-tête `Authorization: Bearer <token>` pour les routes protégées. Le jeton s'obtient avec `POST /api/auth/login` ou `POST /api/auth/verify`.

Codes d'erreur courants : `400` données invalides, `401` non connecté ou jeton invalide, `403` accès refusé (non admin ou ressource d'un autre utilisateur), `404` introuvable, `409` conflit (doublon, stock insuffisant, élément utilisé).

## Authentification

| Méthode | Route | Accès | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | public | Crée un compte `USER`. Champs : `email`, `password`, `firstName`, `lastName`, `phoneNumber`. Renvoie 201 avec `verificationCode`. 409 si l'email existe. |
| POST | `/api/auth/login` | public | Connexion. Champs : `email` (ou `userName`) et `password`. Renvoie `token` et `user`. 401 si invalide. |
| POST | `/api/auth/verify` | public | Valide le code. Champs : `email`, `code`. Renvoie `token` et `user`. |

## Profil

| Méthode | Route | Accès | Description |
| --- | --- | --- | --- |
| GET | `/api/user/profile` | connecté | Profil de l'utilisateur connecté. |
| PUT | `/api/user/profile` | connecté | Modifie `firstName`, `lastName`, `phoneNumber` (ou `phone`), `email`. 409 si l'email est déjà utilisé. |

## Catégories

| Méthode | Route | Accès | Description |
| --- | --- | --- | --- |
| GET | `/api/category` | public | Liste des catégories avec leurs types. |
| GET | `/api/category/{id}` | public | Une catégorie. |
| POST | `/api/category` | admin | Crée une catégorie. Champs : `name`, `code`, `description`, `categoryTypeList` (liste de `{name, code, description}`). |
| PUT | `/api/category/{id}` | admin | Modifie une catégorie. |
| DELETE | `/api/category/{id}` | admin | Supprime une catégorie vide. 409 si des produits l'utilisent. |

## Produits

| Méthode | Route | Accès | Description |
| --- | --- | --- | --- |
| GET | `/api/products` | public | Liste des produits. Filtres possibles : `categoryId`, `typeId`, `slug`, `q`. |
| GET | `/api/products/search?q=...` | public | Recherche par nom, description ou marque. |
| GET | `/api/product/{id}` ou `/api/products/{id}` | public | Détail par identifiant ou par slug. |
| POST | `/api/products` | admin | Crée un produit avec ses variantes et ses ressources. Renvoie 201. |
| PUT | `/api/products/{id}` | admin | Modifie `name`, `description`, `price`, `brand`, `isNewArrival`, `categoryId`, `categoryTypeId`. Le slug est régénéré depuis le nom. Envoyez `isNewArrival` (sinon il passe à `false`). |
| DELETE | `/api/products/{id}` | admin | Supprime un produit et ses avis et lignes de panier. 409 s'il figure dans une commande. |

Champs d'un produit à la création : `name`, `description`, `price`, `brand`, `isNewArrival`, `categoryId`, `categoryTypeId`, `variants` (`color`, `size`, `stockQuantity`, `price`), `productResources` (`name`, `url`, `type`, `isPrimary`).

## Panier (connecté)

| Méthode | Route | Description |
| --- | --- | --- |
| GET | `/api/cart` | Contenu du panier : `id`, `items`, `totalAmount`. |
| POST | `/api/cart/items` | Ajoute un article. Champs : `productId`, `variantId`, `quantity`. Si la variante est déjà là, la quantité s'ajoute. |
| PUT | `/api/cart/items/{variantId}` | Change la quantité. Une quantité `<= 0` supprime l'article. |
| DELETE | `/api/cart/items/{variantId}` | Retire un article. |
| DELETE | `/api/cart` | Vide le panier. Renvoie 204. |

Le panier est stocké dans la table `cart_items` et persiste après un redémarrage. Il est vidé automatiquement après une commande réussie.

## Adresses (connecté)

| Méthode | Route | Description |
| --- | --- | --- |
| GET | `/api/addresses` | Liste des adresses de l'utilisateur. |
| POST | `/api/addresses` | Crée une adresse. Champs : `street`, `city`, `state`, `zipCode`, `phoneNumber`, `country`. |
| PUT | `/api/addresses/{id}` | Modifie une adresse. 403 si elle n'est pas à l'utilisateur. |
| DELETE | `/api/addresses/{id}` | Supprime une adresse. Renvoie 204. |

## Commandes (connecté)

| Méthode | Route | Description |
| --- | --- | --- |
| POST | `/api/orders` | Crée une commande. Champs : `addressId`, `paymentMethod`, `expectedDeliveryDate`, `orderItemRequests` (liste de `{productId, productVariantId, quantity}`). Renvoie 201 avec la commande `CONFIRMED`. |
| GET | `/api/orders` | Commandes de l'utilisateur, les plus récentes d'abord. |
| GET | `/api/orders/{id}` | Détail d'une commande. 403 si elle n'est pas à l'utilisateur. |

Règles serveur : le total est calculé avec les prix en base (le champ `totalAmount` du client est ignoré) ; le stock est vérifié puis décrémenté (409 si insuffisant) ; le panier est vidé après la commande.

## Avis

| Méthode | Route | Accès | Description |
| --- | --- | --- | --- |
| GET | `/api/reviews/product/{productId}` | public | Avis d'un produit. |
| GET | `/api/reviews/product/{productId}/rating` | public | Note moyenne et nombre d'avis : `{average, count}`. |
| POST | `/api/reviews` | connecté | Crée un avis. Champs : `productId`, `rating` (1 à 5), `comment`. 409 si l'utilisateur a déjà noté ce produit. La note du produit est recalculée. |
| DELETE | `/api/reviews/{id}` | auteur ou admin | Supprime un avis et recalcule la note. Renvoie 204. |

## Administration (`/api/admin`, admin uniquement)

| Méthode | Route | Description |
| --- | --- | --- |
| GET | `/api/admin/users` | Liste des utilisateurs. |
| GET | `/api/admin/orders` | Toutes les commandes. |
| GET | `/api/admin/orders/{id}` | Détail d'une commande. |
| PUT | `/api/admin/orders/{id}/status` | Change le statut. Champs : `status` ou `orderStatus`. Valeurs : `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`. Une annulation remet les articles en stock. |

## Divers

- `GET /test` : renvoie « Hello World » (route de test, publique).
- Swagger UI : `/swagger-ui/index.html`, spécification JSON : `/v3/api-docs`.
