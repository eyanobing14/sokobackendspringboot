# Diagramme d'activité — passer une commande

```mermaid
flowchart TB
    Start([Début]) --> Auth{Jeton valide ?}
    Auth -- Non --> E401[401 Non authentifié]
    Auth -- Oui --> Addr{Adresse trouvée ?}
    Addr -- Non --> E404[404 Adresse introuvable]
    Addr -- Oui --> Owner{Adresse de l'utilisateur ?}
    Owner -- Non --> E403[403 Adresse non autorisée]
    Owner -- Oui --> Lines{Lignes fournies ?}

    Lines -- Non --> E400[400 Commande vide]
    Lines -- Oui --> Loop[Pour chaque ligne]
    Loop --> Valid{Produit, variante et quantité valides ?}
    Valid -- Non --> E400b[400 / 404]
    Valid -- Oui --> Price[Lire le prix en base<br/>Total = total + prix × quantité]
    Price --> More{Autre ligne ?}
    More -- Oui --> Loop
    More -- Non --> Stock{Stock suffisant pour<br/>chaque variante ?}
    Stock -- Non --> E409[409 Stock insuffisant<br/>transaction annulée]
    Stock -- Oui --> Dec[Diminuer le stock de chaque variante]
    Dec --> Save[Enregistrer la commande CONFIRMED<br/>et ses articles]
    Save --> Clear[Vider le panier]
    Clear --> End([201 Commande créée])

    E401 --> Stop([Fin])
    E404 --> Stop
    E403 --> Stop
    E400 --> Stop
    E400b --> Stop
    E409 --> Stop
```

Règles clés :

- Le montant `totalAmount` envoyé par le client n'est jamais utilisé.
- La vérification du stock additionne les lignes en double avant contrôle.
- En cas d'erreur, rien n'est écrit : ni commande, ni mouvement de stock.
