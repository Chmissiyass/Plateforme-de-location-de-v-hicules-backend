# DriveEasy — Backend Microservices (Spring Boot & Spring Cloud)

Dépôt officiel du **Backend Microservices DriveEasy**, conçu dans le cadre du module *Développement d'applications web et multimédia (LIM3 B/C - SESAME)* sous la direction de **M. Karim Ben Romdhane**.

---

## 1. Architecture Globale

La solution repose sur une architecture distribuée moderne avec l'écosystème **Spring Cloud** :

```
                                  +-----------------------+
                                  |   Zipkin Monitoring   | (Port 9411)
                                  +-----------^-----------+
                                              | Traces
 +-------------------------+      +-----------+-----------+      +-------------------------+
 | Service Registry Eureka | <----+  Spring Cloud Gateway | +--> | Spring Cloud Config     |
 | (Port 8761)             |      |  (Port 8080)          |      | (Port 8888)             |
 +------------^------------+      +-----------+-----------+      +------------^------------+
              |                               |                               |
              |            +------------------+------------------+            |
              |            |                  |                  |            |
              +----+-------+-------+   +------+------+   +-------+-------+----+
                   | vehicule-svc  |   | client-svc  |   | location-svc  |
                   | (Port 8081)   |   | (Port 8082) |   | (Port 8083)   |
                   +---------------+   +-------------+   +---------------+
```

### Règles Fondamentales Respectées :
- **Stockage 100% en RAM :** Aucune base de données SQL/NoSQL n'est utilisée (conformément à l'interdiction stricte du cahier des charges). Les données sont gérées via des collections thread-safe (`ConcurrentHashMap`, `AtomicLong`).
- **Passerelle unique :** Toutes les requêtes Angular passent par l'API Gateway sur le port `8080`.
- **CORS :** Configuré pour autoriser l'origine `http://localhost:4200`.
- **Filtre personnalisé :** `LoggingGlobalFilter` intercepte et journalise toutes les requêtes, statuts et durées d'exécution.

---

## 2. Inventaire des Composants et Ports

| Composant | Technologie | Port | Rôle |
| :--- | :--- | :--- | :--- |
| **`service-registry`** | Spring Cloud Netflix Eureka Server | **8761** | Annuaire des services et découverte dynamique |
| **`config-server`** | Spring Cloud Config Server | **8888** | Configuration centralisée externalisée |
| **`vehicule-service`** | Spring Boot 3.x (Web) | **8081** | Parc automobile, statuts, disponibilité |
| **`client-service`** | Spring Boot 3.x (Web) | **8082** | Clients, contrôle d'éligibilité légale (âge, permis) |
| **`location-service`** | Spring Boot 3.x (Web) | **8083** | Cycle de vie des locations, calcul prix, pénalités |
| **`api-gateway`** | Spring Cloud Gateway | **8080** | Routage unique, Load Balancing (`lb://`), CORS |
| **`zipkin`** | Docker (`openzipkin/zipkin`) | **9411** | Traçage distribué des requêtes |

---

## 3. Prérequis

- **Java JDK :** Version 25 (LTS)
- **Maven :** Version 3.9+
- **Docker :** Pour lancer Zipkin

Vérification des versions :
```bash
java -version
mvn -version
docker --version
```

---

## 4. Instructions de Lancement Pas à Pas

### Étape 0 : Lancer le monitoring Zipkin (Docker)
```bash
cd backend
docker compose up -d
```
L'interface de monitoring Zipkin est accessible sur : **[http://localhost:9411](http://localhost:9411)**

---

### Étape 1 : Démarrer le Service Registry (Eureka Server)
```bash
cd backend/service-registry
mvn spring-boot:run
```
Tableau de bord Eureka : **[http://localhost:8761](http://localhost:8761)**

---

### Étape 2 : Démarrer le Serveur de Configuration
```bash
cd backend/config-server
mvn spring-boot:run
```
Vérification d'une configuration : **[http://localhost:8888/vehicule-service/default](http://localhost:8888/vehicule-service/default)**

---

### Étape 3 : Démarrer les Microservices Métiers
Ouvrez trois terminaux distincts :

**Terminal 3.1 — vehicule-service (port 8081) :**
```bash
cd backend/vehicule-service
mvn spring-boot:run
```

**Terminal 3.2 — client-service (port 8082) :**
```bash
cd backend/client-service
mvn spring-boot:run
```

**Terminal 3.3 — location-service (port 8083) :**
```bash
cd backend/location-service
mvn spring-boot:run
```

---

### Étape 4 : Démarrer l'API Gateway (port 8080)
```bash
cd backend/api-gateway
mvn spring-boot:run
```

---

### Étape 5 : Lancer le Frontend Angular (port 4200)
```bash
cd ../driveeasy-frontend
npm start
```
Accès à l'application web : **[http://localhost:4200](http://localhost:4200)**

---

## 5. Endpoints REST & Règles Métier

Toutes les requêtes peuvent être testées via la Gateway (`http://localhost:8080/api/...`) :

### A. Véhicules (`/api/vehicules`)
- `GET /api/vehicules` : Liste filtrable par catégorie, carburant, statut, prixMax.
- `GET /api/vehicules/{id}` : Détail d'un véhicule.
- `POST /api/vehicules` : Ajout d'un véhicule (vérification de l'unicité de l'immatriculation $\rightarrow$ **erreur 409 Conflict** sinon).
- `PUT /api/vehicules/{id}` : Modification.
- `DELETE /api/vehicules/{id}` : Suppression (**refusée avec 400 Bad Request** si le véhicule est loué).
- `PATCH /api/vehicules/{id}/statut` : Changement de statut (`DISPONIBLE`, `LOUE`, `MAINTENANCE`).
- `GET /api/vehicules/disponibles` : Véhicules disponibles pour réservation.

### B. Clients (`/api/clients`)
- `GET /api/clients` : Recherche par nom, CIN ou email (`?q=...`).
- `GET /api/clients/{id}` : Détail client.
- `POST /api/clients` : Création (**erreur 409** si CIN, email ou permis existe déjà).
- `GET /api/clients/{id}/eligibilite` : Diagnostic légal en temps réel :
  - Âge $\ge 21$ ans requis
  - Permis de conduire non expiré
- `PATCH /api/clients/{id}/categorie` : Mise à jour de fidélité (`STANDARD`, `FIDELE`, `VIP`).

### C. Locations (`/api/locations`)
- `GET /api/locations` : Liste enrichie (client + véhicule agrégés) filtrable par statut et période.
- `GET /api/locations/{id}` : Détail enrichi d'une location.
- `POST /api/locations/simulation` : Simulation du tarif :
  - $\text{Prix de base} = \text{jours} \times \text{tarif journalier}$
  - Remise de fidélité : **FIDELE : -5%**, **VIP : -10%**
- `POST /api/locations` : Création de réservation (vérifie inter-services l'éligibilité du client et la disponibilité du véhicule).
- `PATCH /api/locations/{id}/depart` : Démarrage du contrat (statut `EN_COURS`, véhicule passe automatiquement à `LOUE`).
- `PATCH /api/locations/{id}/retour` : Clôture du contrat :
  - Contrôle du kilométrage de retour
  - Pénalité de retard automatique : $1{,}5 \times \text{tarif journalier} \times \text{jours de retard}$
  - Remise du véhicule en statut `DISPONIBLE`
  - Surclassement automatique du client (5 locations $\rightarrow$ `FIDELE`, 15 locations $\rightarrow$ `VIP`).
- `PATCH /api/locations/{id}/annulation` : Annulation et libération du véhicule.
- `GET /api/locations/statistiques` : KPIs globaux, CA mensuel et total, taux d'occupation.
