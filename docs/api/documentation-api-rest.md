# Documentation des API REST

**URL de base (API Gateway) :** `http://localhost:8080`  
**Authentification :** Header `Authorization: Bearer <jwt>` requis pour toutes les routes sauf `/auth/**`.

---

## 1. Authentification (`auth-service`)

### `POST /auth/register` — Inscription (`201 Created`)
```json
{
  "username": "admin",
  "password": "password123",
  "role": "ADMIN"
}
```
**Réponse (`201`) :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

### `POST /auth/login` — Connexion (`200 OK`)
```json
{
  "username": "admin",
  "password": "password123"
}
```
**Réponse (`200`) :** identique à `/auth/register`. Erreur `401 Unauthorized` si identifiants invalides.

---

## 2. Clients (`client-service`)

| Méthode | Endpoint | Description | Code |
|---|---|---|---|
| `POST` | `/clients` | Créer un client | `201` |
| `GET` | `/clients` | Lister tous les clients | `200` |
| `GET` | `/clients/{id}` | Consulter un client | `200` / `404` |
| `PUT` | `/clients/{id}` | Modifier un client | `200` / `404` / `409` |
| `DELETE` | `/clients/{id}` | Supprimer un client | `204` / `404` |

**Exemple `POST /clients` :**
```json
{
  "nom": "El Amrani",
  "prenom": "Youssef",
  "email": "youssef@ensa.ac.ma",
  "telephone": "0612345678",
  "adresse": "Agadir"
}
```

---

## 3. Produits (`produit-service`)

| Méthode | Endpoint | Description | Code |
|---|---|---|---|
| `POST` | `/produits` | Créer un produit | `201` |
| `GET` | `/produits` | Lister tous les produits | `200` |
| `GET` | `/produits/{id}` | Consulter un produit | `200` / `404` |
| `PUT` | `/produits/{id}` | Modifier un produit | `200` / `404` |
| `DELETE` | `/produits/{id}` | Supprimer un produit | `204` / `404` |
| `PUT` | `/produits/{id}/stock` | Déduire une quantité du stock | `200` / `409` |

**Exemple `PUT /produits/1/stock` :**
```json
{
  "quantite": 3
}
```

---

## 4. Commandes (`commande-service`)

| Méthode | Endpoint | Description | Code |
|---|---|---|---|
| `POST` | `/commandes` | Créer une commande (`EN_ATTENTE`) | `201` / `404` |
| `GET` | `/commandes` | Lister toutes les commandes | `200` |
| `GET` | `/commandes?clientId={id}` | Filtrer les commandes d'un client | `200` |
| `GET` | `/commandes/{id}` | Consulter une commande et ses lignes | `200` / `404` |
| `POST` | `/commandes/{id}/lignes` | Ajouter un article (si `EN_ATTENTE`) | `200` / `409` |
| `PUT` | `/commandes/{id}/lignes/{ligneId}` | Modifier la quantité (si `EN_ATTENTE`) | `200` / `409` |
| `DELETE` | `/commandes/{id}/lignes/{ligneId}` | Supprimer une ligne (si `EN_ATTENTE`) | `200` / `409` |
| `PUT` | `/commandes/{id}/statut` | Changer le statut (`VALIDEE`, `EXPEDIEE`, `LIVREE`, `ANNULEE`) | `200` / `409` |
| `DELETE` | `/commandes/{id}` | Supprimer une commande | `204` / `404` |

**Exemple `POST /commandes` :**
```json
{
  "clientId": 1
}
```

**Exemple `POST /commandes/1/lignes` :**
```json
{
  "produitId": 1,
  "quantite": 2
}
```

**Exemple `PUT /commandes/1/statut` :**
```json
{
  "statut": "VALIDEE"
}
```

**Format standard des erreurs JSON :**
```json
{
  "timestamp": "2026-12-12T22:10:00",
  "status": 409,
  "message": "Transition interdite de VALIDEE vers LIVREE"
}
```
