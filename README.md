# Gestion des Commandes Clients — Architecture Microservices

Projet universitaire **ENSA Agadir** (Matière : Architecture Logicielle).

## Architecture & Ports

| Service | Port | Base de données | Rôle |
|---|---|---|---|
| `discovery-service` | `8761` | — | Serveur Eureka (Service Discovery) |
| `api-gateway` | `8080` | — | Point d'entrée unique, routage `lb://`, CORS, filtre JWT |
| `auth-service` | `8081` | `auth_db` | Inscription, connexion, génération JWT (BCrypt) |
| `client-service` | `8082` | `client_db` | CRUD Clients |
| `produit-service` | `8083` | `produit_db` | CRUD Produits et gestion du stock |
| `commande-service` | `8084` | `commande_db` | Commandes, lignes, calcul montants, statuts (OpenFeign) |
| `frontend` | `5173` | — | Interface React (Vite) |
| `mysql` | `3306` | MySQL 8 | Base relationnelle (1 schéma isolé par service) |

## Lancement avec Docker Compose (recommandé)

```bash
docker compose up --build -d
```

Accès :
- Application Web : `http://localhost:5173`
- API Gateway : `http://localhost:8080`
- Dashboard Eureka : `http://localhost:8761`

## Lancement des tests unitaires (Maven)

```bash
mvn test
```

## Documentation & Livrables

- Collection Postman : `postman/gestion-commandes.postman_collection.json`
- Diagrammes UML (PlantUML) : `docs/uml/`
- Documentation Architecture & API : `docs/architecture/`, `docs/api/`
- Rapport technique : `docs/rapport/rapport-technique.docx`
