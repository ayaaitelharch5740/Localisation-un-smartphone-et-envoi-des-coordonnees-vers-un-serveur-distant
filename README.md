# GPS Tracker — Lab Android + PHP/MySQL

## Description

Application mobile Android de géolocalisation connectée à un backend PHP/MySQL.
Le smartphone capte sa position GPS et envoie automatiquement les coordonnées
vers un serveur web qui les stocke en base de données.

---

## Objectifs pédagogiques

- Récupérer la latitude et la longitude d'un smartphone Android
- Comprendre le rôle des permissions Android liées à la localisation
- Envoyer des données d'une application Android vers un service PHP via HTTP POST
- Enregistrer les coordonnées dans une base de données MySQL
- Structurer un projet mobile connecté à un backend selon une architecture en couches

---

## Architecture du système

```
Smartphone Android
       |
       |  HTTP POST (latitude, longitude, date, device_id)
       v
Serveur PHP (savePosition.php)
       |
       v
Base de données MySQL (gps_tracker → gps_records)
```

---

## Stack technique

| Côté            | Technologie         |
|-----------------|---------------------|
| Mobile          | Android (Java)      |
| Communication   | Volley (HTTP)       |
| Serveur         | PHP 8+              |
| Base de données | MySQL / phpMyAdmin  |
| Outil de dev    | Android Studio      |
| Serveur local   | XAMPP / WAMP        |

---

## Structure du projet

### Partie serveur (PHP)

```
gps_tracker/
├── model/
│   └── GpsRecord.php          # Classe métier
├── db/
│   └── DbConnection.php       # Connexion PDO
├── contract/
│   └── IRepository.php        # Interface DAO
├── service/
│   └── TrackingService.php    # Logique d'accès aux données
└── savePosition.php           # Point d'entrée HTTP
```

### Partie mobile (Android)

```
GpsTrackerApp/
└── app/src/main/
    ├── java/com/example/gpstrackerapp/
    │   └── MainActivity.java        # Activité principale
    ├── res/layout/
    │   └── activity_main.xml        # Interface utilisateur
    └── AndroidManifest.xml          # Permissions
```

---

## Base de données

- **Nom de la base** : `gps_tracker`
- **Table** : `gps_records`

| Colonne     | Type         | Description                       |
|-------------|--------------|-----------------------------------|
| id          | INT (PK, AI) | Identifiant unique                |
| latitude    | DOUBLE       | Coordonnée nord-sud               |
| longitude   | DOUBLE       | Coordonnée est-ouest              |
| recorded_at | DATETIME     | Date et heure de l'enregistrement |
| device_id   | VARCHAR(60)  | Identifiant du smartphone         |
| ip_address  | VARCHAR(45)  | Adresse IP du client              |

---

## Permissions Android requises

| Permission             | Rôle                                |
|------------------------|-------------------------------------|
| ACCESS_FINE_LOCATION   | Accès au GPS précis                 |
| ACCESS_COARSE_LOCATION | Localisation approximative (réseau) |
| INTERNET               | Communication avec le serveur       |

---

## Fonctionnement général

1. L'application démarre et demande les permissions nécessaires
2. Le `LocationManager` s'abonne aux mises à jour GPS
3. À chaque nouvelle position détectée, l'interface est mise à jour
4. Une requête HTTP POST est envoyée automatiquement au serveur
5. Le serveur PHP valide les paramètres reçus
6. Un objet `GpsRecord` est créé et transmis au `TrackingService`
7. Les données sont insérées dans la table `gps_records` via PDO
8. Le serveur répond en JSON (`status`, `message`)
9. L'application affiche la confirmation du dernier envoi

---

## Configuration

Avant de lancer l'application, modifier l'URL du serveur dans `MainActivity.java` :

```
private static final String SERVER_URL = "http://VOTRE_IP/gps_tracker/savePosition.php";
```

Remplacer `VOTRE_IP` par l'adresse IP locale de la machine hébergeant le serveur
(ex : `192.168.1.10`). Le smartphone et le serveur doivent être sur le même réseau local.

---

## Lancement et test

### Serveur
1. Démarrer Apache et MySQL via XAMPP ou WAMP
2. Importer le script SQL pour créer la base et la table
3. Placer le dossier `gps_tracker/` dans le répertoire `htdocs/` ou `www/`
4. Vérifier l'accès à `http://VOTRE_IP/gps_tracker/savePosition.php`

### Application Android
1. Ouvrir le projet dans Android Studio
2. Mettre à jour l'URL du serveur dans `MainActivity.java`
3. Lancer l'application sur un téléphone réel ou un émulateur
4. Accepter toutes les permissions au démarrage
5. Activer le GPS du téléphone

### Vérification
- Ouvrir phpMyAdmin
- Consulter la table `gps_records`
- Chaque déplacement détecté doit produire une nouvelle ligne

---

## Résultat attendu

- L'interface affiche en temps réel la latitude, la longitude et la précision
- Chaque nouvelle position est automatiquement envoyée au serveur
- L'heure du dernier envoi réussi est affichée dans l'interface
- Les données apparaissent dans la base MySQL après chaque mise à jour GPS
