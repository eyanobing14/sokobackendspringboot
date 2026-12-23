# Cas d'utilisation

```mermaid
flowchart LR
    Visiteur((Visiteur))
    Client((Utilisateur connecté))
    Admin((Administrateur))

    subgraph Soko["Backend Soko"]
        UC1[S'inscrire]
        UC2[Se connecter]
        UC3[Vérifier le compte]
        UC4[Consulter le catalogue]
        UC5[Rechercher un produit]
        UC6[Voir un produit et ses avis]
        UC7[Gérer son profil]
        UC8[Gérer son panier]
        UC9[Gérer ses adresses]
        UC10[Passer une commande]
        UC11[Consulter ses commandes]
        UC12[Écrire un avis]
        UC13[Supprimer son avis]
        UC14[Gérer les catégories]
        UC15[Gérer les produits]
        UC16[Consulter les utilisateurs]
        UC17[Consulter toutes les commandes]
        UC18[Changer le statut d'une commande]
        UC19[Supprimer un avis]
    end

    Visiteur --> UC1
    Visiteur --> UC2
    Visiteur --> UC3
    Visiteur --> UC4
    Visiteur --> UC5
    Visiteur --> UC6

    Client --> UC7
    Client --> UC8
    Client --> UC9
    Client --> UC10
    Client --> UC11
    Client --> UC10
    Client --> UC12
    Client --> UC13
    Client -.->|hérite| Visiteur

    UC10 -.->|inclut| UC8
    UC10 -.->|inclut| UC9
    UC10 -.->|inclut| UC4

    Admin --> UC14
    Admin --> UC15
    Admin --> UC16
    Admin --> UC17
    Admin --> UC18
    Admin --> UC19
    Admin -.->|hérite| Client

    UC16 -.->|exige| UC2
    UC18 -.->|exige| UC2
```

Acteurs et droits :

- **Visiteur** : routes publiques uniquement.
- **Utilisateur connecté** : tout le parcours acheteur, avec jeton valide.
- **Administrateur** : utilisateur avec le rôle `ADMIN`, accès aux routes `/api/admin/**`, aux produits et aux catégories en écriture, et suppression de tout avis.
