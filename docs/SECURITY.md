# Sécurité du backend Soko

## Rôles

Chaque utilisateur a un rôle stocké dans le champ `role` : `USER` par défaut, `ADMIN` pour les administrateurs.

- Le rôle `ADMIN` n'est jamais attribué par l'inscription publique.
- Le premier compte admin est créé au démarrage par `AdminInitializer` s'il n'existe aucun admin.
  - Email : variable `SOKO_ADMIN_EMAIL` (défaut `admin@soko.local`).
  - Mot de passe : variable `SOKO_ADMIN_PASSWORD` (défaut `Admin1234!`).
  - Si l'email existe déjà sans rôle admin, ce compte est promu admin.
- Pour ajouter un autre admin, créez un compte normal puis passez son champ `role` à `ADMIN` en base.

## Jetons (JWT)

- Les jetons sont signés en HMAC-SHA256 par `TokenService`.
- Ils contiennent l'identifiant utilisateur (`sub`), l'email et la date d'expiration (`exp`).
- Durée de vie : 7 jours.
- La clé vient de `SOKO_JWT_SECRET`. Si elle est absente, une clé aléatoire est générée et un avertissement est écrit dans les logs. Si elle est fournie mais fait moins de 32 caractères, le serveur refuse de démarrer.
- Pour produire une clé solide : `openssl rand -base64 48`.
- Ne jamais écrire la clé dans le dépôt. Utilisez une variable d'environnement ou un gestionnaire de secrets.

## Contrôle d'accès

`SecurityConfig` laisse passer les requêtes au niveau de Spring Security. Le contrôle se fait dans les contrôleurs avec `CurrentUserService` :

- `requireUser(request)` : renvoie 401 si le jeton est absent, invalide ou expiré.
- `requireAdmin(request)` : renvoie 401 sans jeton, puis 403 si l'utilisateur n'a pas le rôle `ADMIN`.

Routes protégées par `requireAdmin` :

- `POST /api/products`, `PUT /api/products/{id}`, `DELETE /api/products/{id}`
- `POST /api/category`, `PUT /api/category/{id}`, `DELETE /api/category/{id}`
- Toutes les routes `/api/admin/**`

Routes protégées par `requireUser` :

- `/api/user/profile`
- `/api/cart/**`
- `/api/addresses/**`
- `/api/orders/**`
- `POST /api/reviews` et `DELETE /api/reviews/{id}` (suppression par l'auteur ou un admin)

Routes publiques : `GET /api/products`, `GET /api/category`, `GET /api/reviews/product/**`, `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/verify`.

## Règles métier contrôlées par le serveur

- **Total des commandes** : le montant envoyé par le client est ignoré. Le serveur calcule le total avec les prix des variantes en base.
- **Stock** : le serveur vérifie le stock avant la commande (409 si insuffisant, lignes en double comprises), puis le décrémente.
- **Annulation** : passer une commande à `CANCELLED` remet les articles en stock.
- **Panier** : il est vidé après une commande réussie.
- **Propriété des données** : un utilisateur ne voit et ne modifie que ses adresses, commandes et panier.

## Mots de passe

Les mots de passe sont hachés avec BCrypt avant stockage et ne sont jamais renvoyés par l'API.

## Points à compléter pour la production

- Changer le mot de passe admin par défaut.
- Définir `SOKO_JWT_SECRET` et les identifiants PostgreSQL via variables d'environnement.
- Le code de vérification d'inscription est renvoyé dans la réponse et le code `123456` est toujours accepté (pratique de développement). À retirer en production.
- Une déconnexion côté serveur (révocation des jetons) n'existe pas. Un jeton reste valable jusqu'à son expiration.
- La route `/test` et Swagger sont ouvertes sans authentification.
- Ajouter une limitation du nombre de tentatives de connexion.
