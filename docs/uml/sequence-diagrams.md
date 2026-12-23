# Diagrammes de séquence

## 1. Inscription et vérification

```mermaid
sequenceDiagram
    actor U as Visiteur
    participant A as AuthController
    participant UR as UserRepository
    participant DB as PostgreSQL

    U->>A: POST /api/auth/register {email, password, ...}
    A->>UR: findByEmailIgnoreCase(email)
    UR->>DB: SELECT user
    DB-->>UR: résultat
    alt email déjà utilisé
        A-->>U: 409 "Un compte existe déjà"
    else email libre
        A->>A: BCrypt encode(password) + code aléatoire
        A->>UR: save(User role=USER, verified=false)
        UR->>DB: INSERT users
        A-->>U: 201 {user, verificationCode}
    end

    U->>A: POST /api/auth/verify {email, code}
    A->>UR: findByEmailIgnoreCase(email)
    alt code valide (stocké ou 123456)
        A->>UR: save(User verified=true)
        A-->>U: 200 {token, user}
    else code invalide
        A-->>U: 400 "Code invalide ou expiré"
    end
```

## 2. Connexion

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant A as AuthController
    participant UR as UserRepository
    participant TS as TokenService
    participant DB as PostgreSQL

    U->>A: POST /api/auth/login {email ou userName, password}
    A->>UR: findByEmailIgnoreCase(identifiant)
    UR->>DB: SELECT user
    DB-->>UR: user ou vide
    alt utilisateur absent ou mot de passe faux
        A-->>U: 401 "Identifiants invalides"
    else OK
        A->>TS: generateToken(user)
        TS->>TS: HMAC-SHA256 avec SOKO_JWT_SECRET, exp = maintenant + 7 jours
        TS-->>A: token
        A-->>U: 200 {token, user}
    end
```

## 3. Ajout au panier

```mermaid
sequenceDiagram
    actor U as Utilisateur connecté
    participant C as CartController
    participant CU as CurrentUserService
    participant TS as TokenService
    participant S as CartService
    participant PR as ProductRepository
    participant VR as ProductVariantRepository
    participant CR as CartItemRepository
    participant DB as PostgreSQL

    U->>C: POST /api/cart/items {productId, variantId, quantity} + Bearer token
    C->>CU: getUserId(request)
    CU->>TS: getUserId("Bearer ...")
    alt jeton absent ou invalide
        CU-->>C: 401 Non authentifié
        C-->>U: 401
    else jeton valide
        CU-->>C: userId
        C->>S: addItem(userId, productId, variantId, quantity)
        S->>PR: findById(productId)
        S->>VR: findById(variantId)
        alt variante absente ou d'un autre produit
            S-->>C: 400
        else quantité < 1
            S-->>C: 400
        else OK
            S->>CR: findByUserIdAndVariantId(userId, variantId)
            alt article déjà présent
                S->>CR: save(item avec quantity + quantity)
            else nouvel article
                S->>CR: save(CartItem)
            end
            CR->>DB: INSERT/UPDATE cart_items
            S->>CR: findByUserId(userId)
            S-->>C: {id, items, totalAmount}
            C-->>U: 200 panier mis à jour
        end
    end
```

## 4. Commande avec contrôle du total, du stock et vidage du panier

```mermaid
sequenceDiagram
    actor U as Utilisateur connecté
    participant O as OrderController
    participant CU as CurrentUserService
    participant AR as AddressRepository
    participant PR as ProductRepository
    participant VR as ProductVariantRepository
    participant OR as OrderRepository
    participant CS as CartService
    participant CR as CartItemRepository
    participant DB as PostgreSQL

    U->>O: POST /api/orders {addressId, orderItemRequests, totalAmount, ...}
    O->>CU: requireUser(request)
    CU-->>O: user
    O->>AR: findById(addressId)
    alt adresse absente
        O-->>U: 404
    else adresse d'un autre utilisateur
        O-->>U: 403
    end

    loop chaque ligne orderItemRequests
        O->>PR: findById(productId)
        O->>VR: findById(productVariantId)
        alt variante d'un autre produit ou quantité < 1
            O-->>U: 400
        end
        O->>O: prix = variant.getPrice(), total += prix × quantité
        O->>O: cumul quantité demandée par variante
    end

    alt aucune ligne
        O-->>U: 400 "La commande ne contient aucun article"
    end

    loop chaque variante demandée
        alt stock < quantité demandée
            O-->>U: 409 "Stock insuffisant"
        end
    end

    loop chaque variante demandée
        O->>VR: save(stock - quantité)
        VR->>DB: UPDATE product_variant
    end

    Note over O: totalAmount du client ignoré ;<br/>totalAmount = total calculé
    O->>OR: save(Order status=CONFIRMED, items)
    OR->>DB: INSERT orders + order_items
    O->>CS: clear(userId)
    CS->>CR: deleteByUserId(userId)
    CR->>DB: DELETE FROM cart_items
    O-->>U: 201 {commande}
```

Si une étape échoue, la transaction est annulée : aucun stock modifié, aucune commande enregistrée, le panier reste intact.

## 5. Création d'un avis

```mermaid
sequenceDiagram
    actor U as Utilisateur connecté
    participant R as ReviewController
    participant CU as CurrentUserService
    participant PR as ProductRepository
    participant RR as ReviewRepository
    participant PS as ProductService
    participant DB as PostgreSQL

    U->>R: POST /api/reviews {productId, rating, comment}
    R->>CU: requireUser(request)
    CU-->>R: user
    R->>R: vérifier rating entre 1 et 5
    R->>PR: findById(productId)
    alt produit absent
        R-->>U: 404
    end
    R->>RR: findByProductIdAndUserId(productId, userId)
    alt avis déjà écrit
        R-->>U: 409 "You have already reviewed this product"
    else OK
        R->>RR: save(Review)
        RR->>DB: INSERT reviews
        R->>PS: recalculateRating(productId)
        PS->>RR: findByProductIdOrderByCreatedAtDesc(productId)
        PS->>PR: save(product avec rating moyen)
        R-->>U: 201 {review}
    end
```

## 6. Création d'un produit par un admin

```mermaid
sequenceDiagram
    actor AD as Administrateur
    participant P as ProductController
    participant CU as CurrentUserService
    participant S as ProductService
    participant PR as ProductRepository
    participant DB as PostgreSQL

    AD->>P: POST /api/products {name, price, categoryId, variants, ...} + Bearer token
    P->>CU: requireAdmin(request)
    CU->>CU: requireUser puis contrôle du rôle ADMIN
    alt visiteur
        CU-->>P: 401
        P-->>AD: 401
    else utilisateur non admin
        CU-->>P: 403
        P-->>AD: 403
    else admin
        CU-->>P: admin
        P->>S: addProduct(dto)
        S->>S: slug depuis le nom, variantes, ressources
        S->>PR: save(product)
        PR->>DB: INSERT products, product_variant, product_resources
        S-->>P: product
        P-->>AD: 201 {product}
    end
```

## 7. Changement de statut et annulation d'une commande par un admin

```mermaid
sequenceDiagram
    actor AD as Administrateur
    participant A as AdminController
    participant CU as CurrentUserService
    participant OR as OrderRepository
    participant VR as ProductVariantRepository
    participant DB as PostgreSQL

    AD->>A: PUT /api/admin/orders/{id}/status {status}
    A->>CU: requireAdmin(request)
    CU-->>A: admin
    A->>OR: findById(id)
    alt commande absente
        A-->>AD: 404
    else statut hors liste
        A-->>AD: 400
    else statut valide
        alt passage à CANCELLED et commande pas déjà annulée
            loop chaque article de la commande
                A->>VR: save(stock + quantité)
                VR->>DB: UPDATE product_variant
            end
        end
        A->>OR: save(order avec orderStatus)
        OR->>DB: UPDATE orders
        A-->>AD: 200 {order}
    end
```
