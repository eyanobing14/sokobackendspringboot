# Diagramme de déploiement

```mermaid
flowchart LR
    subgraph Poste["Poste de développement"]
        Browser["Navigateur<br/>React / Vite<br/>http://localhost:5173"]
        Front["Serveur Vite (dev)"]
        Java["JVM 21<br/>Spring Boot 3.4.5<br/>http://localhost:8080"]
        PG["PostgreSQL 17<br/>localhost:5432<br/>base : soko"]
        Browser --> Front
        Front -->|"/api et localhost:8080<br/>JSON + Bearer token"| Java
        Java -->|"JDBC"| PG
    end

    Java -.->|"SOKO_JWT_SECRET"| Env["Variables d'environnement<br/>DB_USERNAME, DB_PASSWORD<br/>SOKO_ADMIN_EMAIL, SOKO_ADMIN_PASSWORD"]
```

## Production recommandée

```mermaid
flowchart LR
    User((Utilisateur)) -->|"HTTPS"| Proxy["Reverse proxy / HTTPS<br/>(CORS et domaine configurés)"]
    Proxy --> App["Backend Spring Boot<br/>(jar exécutable)"]
    App -->|"JDBC avec SSL"| DBS[(PostgreSQL géré)]
    App --> Secret["Gestionnaire de secrets<br/>SOKO_JWT_SECRET, mot de passe DB,<br/>mot de passe admin"]
```

Points de déploiement :

- Le secret et les mots de passe viennent de variables d'environnement, jamais du dépôt.
- Le CORS de `SecurityConfig` n'autorise pour l'instant que `http://localhost:5173` et `http://127.0.0.1:5173`. En production, il faut ajouter le domaine du frontend.
- Les tables sont créées par Hibernate (`ddl-auto=update`). Pour la production, prévoir un outil de migration (Flyway ou Liquibase).
