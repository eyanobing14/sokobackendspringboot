# Diagrammes d'états

## Commande

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : POST /api/orders (stock décrémenté, panier vidé)
    CONFIRMED --> PENDING : PUT /api/admin/orders/{id}/status
    PENDING --> CONFIRMED : PUT /api/admin/orders/{id}/status
    CONFIRMED --> SHIPPED : PUT /api/admin/orders/{id}/status
    SHIPPED --> DELIVERED : PUT /api/admin/orders/{id}/status
    CONFIRMED --> CANCELLED : PUT /api/admin/orders/{id}/status (stock remis)
    PENDING --> CANCELLED : PUT /api/admin/orders/{id}/status (stock remis)
    SHIPPED --> CANCELLED : PUT /api/admin/orders/{id}/status (stock remis)
    CANCELLED --> CANCELLED : nouvelle demande (pas de double remise en stock)
    DELIVERED --> [*]
    CANCELLED --> [*]
```

Le statut initial est toujours `CONFIRMED`. Les valeurs acceptées sont `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`. Toute autre valeur donne une erreur 400. La remise en stock n'a lieu qu'au premier passage à `CANCELLED`.

## Article du panier

```mermaid
stateDiagram-v2
    [*] --> Absent
    Absent --> DansLePanier : POST /api/cart/items
    DansLePanier --> DansLePanier : POST /api/cart/items (quantité ajoutée)
    DansLePanier --> DansLePanier : PUT /api/cart/items/{variantId} quantité > 0
    DansLePanier --> Absent : PUT quantité <= 0
    DansLePanier --> Absent : DELETE /api/cart/items/{variantId}
    DansLePanier --> Absent : DELETE /api/cart
    DansLePanier --> Absent : commande réussie
```

## Compte utilisateur

```mermaid
stateDiagram-v2
    [*] --> NonVerifie : POST /api/auth/register
    NonVerifie --> Verifie : POST /api/auth/verify code valide
    Verifie --> Verifie : connexion
    NonVerifie --> NonVerifie : connexion (autorisée)
    Verifie --> Admin : promotion (base ou AdminInitializer)
    Admin --> Admin : connexion
```
