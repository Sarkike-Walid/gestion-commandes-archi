# Documentation de l'Architecture — Gestion des Commandes Clients

**Établissement :** ENSA Agadir — Module Architecture Logicielle  
**Stack :** Java 17, Spring Boot 3.3.5, Spring Cloud 2023.0.3, MySQL 8, React (Vite), Docker Compose

---

## 1. Vue d'ensemble

Le système repose sur une **architecture microservices** découpée par domaine métier, où chaque service est autonome, déployable indépendamment et possède sa propre base de données relationnelle (**Database-per-Service pattern**).

### Principes directeurs
- **Séparation des responsabilités** : chaque microservice gère un unique sous-domaine (`auth`, `client`, `produit`, `commande`).
- **Zéro base partagée** : aucune clé étrangère SQL inter-services ; les références externes se font uniquement par identifiant (`clientId`, `produitId`).
- **Point d'entrée unique** : toutes les requêtes clients (React / Postman) transitent par `api-gateway` (`8080`).
- **Découverte dynamique** : aucun port ou IP n'est codé en dur grâce à Netflix Eureka (`8761`).
- **Sécurité centralisée** : authentification stateless par **JWT (HMAC-SHA)** émis par `auth-service` et vérifié sur `api-gateway`.

---

## 2. Cartographie des services

| Service | Port | Base MySQL | Responsabilité |
|---|---|---|---|
| `discovery-service` | `8761` | — | Serveur Eureka (registre des instances) |
| `api-gateway` | `8080` | — | Routage `lb://`, CORS réactif (WebFlux), filtre JWT |
| `auth-service` | `8081` | `auth_db` | Inscription, connexion, hashage BCrypt, génération JWT |
| `client-service` | `8082` | `client_db` | CRUD Clients |
| `produit-service` | `8083` | `produit_db` | CRUD Produits et déduction du stock |
| `commande-service` | `8084` | `commande_db` | Commandes, lignes, calcul des montants, machine à états |
| `frontend` | `5173` | — | Interface utilisateur React (Vite) |

---

## 3. Communication inter-services

1. **Client -> Gateway (`8080`)** : requêtes REST/JSON avec header `Authorization: Bearer <jwt>`.
2. **Gateway -> Microservices (`lb://<nom-service>`)** : `JwtAuthenticationFilter` valide le token, injecte `X-Auth-User` et `X-Auth-Role`, puis route vers le service résolu via Eureka.
3. **`commande-service` -> `client-service` & `produit-service` (OpenFeign)** :
   - À la création d'une commande : `GET /clients/{id}` vérifie que le client existe.
   - À l'ajout/modification d'une ligne : `GET /produits/{id}` vérifie le stock et fige le `prixUnitaire`.
   - Au passage au statut `VALIDEE` : `PUT /produits/{id}/stock` déduit les quantités commandées (ou rejette en HTTP `409 Conflict` si stock insuffisant).

---

## 4. Gestion des erreurs & Observabilité

- Chaque microservice dispose d'un `@RestControllerAdvice` (`GlobalExceptionHandler`) renvoyant un format JSON homogène `{timestamp, status, message}`.
- Codes HTTP normalisés : `201` (création), `200` (succès), `204` (suppression), `400` (validation DTO), `401` (JWT absent/invalide), `404` (ressource introuvable), `409` (conflit métier : email dupliqué, stock insuffisant, transition de statut interdite).
- Tous les services exposent `/actuator/health` pour les healthchecks Docker.
