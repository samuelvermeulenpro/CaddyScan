# SVPRO CaddyScan

> Application Android de scan et gestion de produits — **SV Pro**  
> Samuel Vermeulen · Consultant Informatique & Internet

---

## Présentation

**SVPRO CaddyScan** est une application Android permettant de scanner le code-barres d'un produit, de récupérer automatiquement ses informations depuis la base collaborative **Open Food Facts**, puis de constituer et gérer une liste personnelle de produits. Les produits peuvent être organisés par groupes, édités manuellement, illustrés par une photo, et sauvegardés au format JSON pour être transférés sur un autre appareil.

---

## Fonctionnalités

### Scan & enrichissement automatique
- Scan en temps réel via la caméra arrière (CameraX + ML Kit)
- Formats supportés : EAN-13, EAN-8, UPC-A, UPC-E, QR Code, Data Matrix
- Récupération automatique des informations produit : nom, marque, quantité, catégories, ingrédients, Nutri-score, image
- Fallback vers la saisie manuelle si le produit n'est pas référencé

### Gestion de la liste
- Liste groupée par catégorie avec en-têtes de section
- Bascule entre tri **par groupe** et tri **par date** de scan
- Accès à la fiche détail de chaque produit
- Mise en évidence visuelle des produits sans nom (orange)

### Ajout manuel
- Formulaire complet : code-barres, nom, marque, quantité, groupe, Nutri-score, catégories, ingrédients
- Saisie du code-barres par clavier ou via le scanner intégré au formulaire
- Auto-complétion du champ groupe basée sur les groupes existants

### Édition
- Modification de tous les champs d'un produit existant
- Accès depuis la liste (bouton ✏️) ou depuis la fiche détail (menu toolbar)
- Redirection automatique vers l'édition si un produit scanné est inconnu

### Image produit
- Prise de photo directement depuis l'appareil photo
- Sélection depuis la galerie / gestionnaire de fichiers
- Compression et stockage local (cache privé de l'app)
- Aucune permission supplémentaire requise (FileProvider + SAF)

### Groupes & catégories
- Champ groupe libre sur chaque produit
- Les groupes existants sont proposés en auto-complétion
- Affichage en sections dans la liste principale
- Produits sans groupe regroupés sous *« Sans groupe »*

### Sauvegarde (Export / Import)
- Export de la liste au format **JSON** horodaté via le sélecteur de fichiers Android
- Import depuis un fichier JSON (doublons détectés et ignorés)
- Compatible avec le partage entre appareils (Drive, e-mail, USB…)
- Aucune permission de stockage requise (Storage Access Framework)

### Apparence
- Thème aux couleurs **SV Pro**, aligné sur la charte graphique de Taskman
- **Mode sombre automatique** : l'application suit le réglage clair/sombre d'Android, y compris la programmation horaire
- Barre d'outils claire (ou bleu nuit en mode sombre) soulignée d'un liseré dégradé marine → bleu ciel → gris
- Pastille Nutri-score aux couleurs officielles, lisible dans les deux modes

| | Mode clair | Mode sombre |
|---|---|---|
| Fond | `#F3F6F9` | `#0B1A2A` |
| Cartes / barre d'outils | `#FFFFFF` | `#112538` |
| Titres, icônes, liens | `#0C3C65` | `#5BB8E8` |
| Boutons | `#0C3C65` | `#1F6FA8` |
| Texte / texte secondaire | `#1B2A38` / `#667584` | `#E6EDF3` / `#93A4B5` |

### À propos
- Logo SV Pro, version, auteur
- Mention de la licence AGPL-3.0 avec lien vers le texte officiel
- Liste complète des bibliothèques open source avec liens

---

## Captures d'écran

<p align="center"><img src="docs/screenshots/icon.png" alt="Icône SVPRO CaddyScan dans l'écran des applications" width="260"></p>

| | Liste groupée | Fiche produit | Ajout manuel |
|:---:|:---:|:---:|:---:|
| **Clair** | ![Liste groupée — mode clair](docs/screenshots/list-light.jpg) | ![Fiche produit — mode clair](docs/screenshots/detail-light.jpg) | ![Ajout manuel — mode clair](docs/screenshots/add-light.jpg) |
| **Sombre** | ![Liste groupée — mode sombre](docs/screenshots/list-dark.jpg) | ![Fiche produit — mode sombre](docs/screenshots/detail-dark.jpg) | ![Ajout manuel — mode sombre](docs/screenshots/add-dark.jpg) |

*Captures réalisées sur Galaxy Tab S5e (Android 11), version 1.1.0 ; icône en version 1.1.1.*

### Téléphone

| Liste groupée | Fiche produit | Modifier le produit | À propos |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/Screenshot_20261221-182249_CaddyScan.jpg" alt="Liste groupée — téléphone" width="200"> | <img src="docs/screenshots/Screenshot_20261221-181049_CaddyScan.jpg" alt="Fiche produit — téléphone" width="200"> | <img src="docs/screenshots/Screenshot_20261221-182300_CaddyScan.jpg" alt="Modifier le produit — téléphone" width="200"> | <img src="docs/screenshots/Screenshot_20261221-181642_CaddyScan.jpg" alt="À propos — téléphone" width="200"> |

*Captures réalisées sur téléphone, version 1.1.0 (avant le renommage en SVPRO CaddyScan).*

---

## Stack technique

| Composant | Librairie | Version |
|---|---|---|
| Langage | Java | 17 |
| SDK minimum | Android 9 (API 28) | — |
| SDK cible | Android 17 (API 37) | — |
| Caméra | AndroidX CameraX | 1.3.1 |
| Scan codes-barres | Google ML Kit | 17.2.0 |
| API produits | Open Food Facts | REST v0 |
| Client HTTP | Retrofit 2 + OkHttp | 2.9.0 / 4.11.0 |
| Sérialisation JSON | Gson | — |
| Base de données locale | AndroidX Room | 2.6.1 |
| Chargement d'images | Glide | 4.16.0 |
| UI | Material Components for Android | 1.11.0 |

---

## Architecture du projet

```
CaddyScan/
└── app/src/main/
    ├── java/fr/svpro/caddyscan/
    │   ├── activities/
    │   │   ├── MainActivity.java          # Liste principale + menu
    │   │   ├── ScannerActivity.java       # Caméra + détection code-barres
    │   │   ├── AddProductActivity.java    # Formulaire d'ajout manuel
    │   │   ├── EditProductActivity.java   # Formulaire d'édition
    │   │   ├── ProductDetailActivity.java # Fiche produit complète
    │   │   └── AboutActivity.java         # À propos / licences
    │   ├── adapters/
    │   │   ├── GroupedProductAdapter.java # RecyclerView avec headers de groupe
    │   │   └── ProductAdapter.java        # Interface de callbacks
    │   ├── database/
    │   │   ├── AppDatabase.java           # Room DB (version 2, migration incluse)
    │   │   └── ProductDao.java            # Requêtes SQL (groupées, distinctes…)
    │   ├── models/
    │   │   ├── Product.java               # Entité Room + champ group
    │   │   └── OpenFoodFactsResponse.java # Modèle de réponse API
    │   └── utils/
    │       ├── RetrofitClient.java        # Singleton client HTTP
    │       ├── OpenFoodFactsApi.java      # Interface Retrofit
    │       ├── BackupManager.java         # Export / Import JSON
    │       ├── ImagePickerHelper.java     # Caméra, galerie, compression
    │       └── GroupFieldHelper.java      # Auto-complétion groupes
    └── res/
        ├── layout/                        # 6 activités + 2 items RecyclerView
        ├── drawable/                      # Icônes vectorielles + logo
        ├── values/                        # Couleurs (mode clair), thème, strings
        ├── values-night/                  # Couleurs du mode sombre
        ├── menu/                          # Menus toolbar
        └── xml/
            └── file_paths.xml             # Chemins FileProvider
```

---

## Base de données

Schéma Room — table `products` (version 2) :

| Colonne | Type | Description |
|---|---|---|
| `barcode` | TEXT (PK) | Code-barres — clé primaire |
| `name` | TEXT | Nom du produit |
| `brand` | TEXT | Marque |
| `quantity` | TEXT | Quantité (ex : 500g) |
| `imageUrl` | TEXT | URL distante ou URI locale |
| `categories` | TEXT | Catégories Open Food Facts |
| `nutriscore` | TEXT | Grade A → E |
| `ingredients` | TEXT | Liste des ingrédients |
| `group` | TEXT | Groupe / catégorie personnalisé *(v2)* |
| `scannedAt` | INTEGER | Timestamp Unix (ms) |

**Migration v1 → v2 :** `ALTER TABLE products ADD COLUMN 'group' TEXT`

---

## Format de sauvegarde JSON

```json
{
  "version": "1",
  "exported_at": "2026-08-22T11:30:00",
  "count": 2,
  "products": [
    {
      "barcode": "3017620422003",
      "name": "Nutella",
      "brand": "Ferrero",
      "quantity": "400g",
      "imageUrl": "https://...",
      "categories": "Pâtes à tartiner",
      "nutriscore": "E",
      "ingredients": "Sucre, huile de palme...",
      "group": "Petit-déjeuner",
      "scannedAt": 1724320200000
    }
  ]
}
```

---

## Permissions

| Permission | Usage | Obligatoire |
|---|---|---|
| `CAMERA` | Scan de codes-barres + prise de photo | Oui |
| `INTERNET` | Appels API Open Food Facts | Oui |

> Aucune permission de stockage (`READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`) n'est requise grâce au **Storage Access Framework** et au **FileProvider**.

---

## Installation & compilation

### Prérequis
- Android Studio récent, compatible Android Gradle Plugin 9.2 (Gradle 9.7)
- JDK 17+
- Appareil Android 9+ (API 28+) à processeur ARM, avec caméra
  (les ABI sont limitées à `arm64-v8a` / `armeabi-v7a` : retirer `abiFilters` dans `app/build.gradle` pour un émulateur x86)

### Étapes

```bash
# 1. Cloner le dépôt
git clone https://github.com/samuelvermeulenpro/CaddyScan.git

# 2. Ouvrir dans Android Studio
#    File → Open → dossier CaddyScan

# 3. Synchroniser Gradle (automatique à l'ouverture)

# 4. Lancer sur un appareil connecté
#    Run → Run 'app'  (Maj+F10)
```

### Signature des builds release

Les identifiants de signature sont lus dans un fichier `keystore.properties` à la racine du projet (ignoré par Git, tout comme le keystore) :

```properties
storeFile=caddyscan.jks
storePassword=…
keyAlias=key0
keyPassword=…
```

```bash
./gradlew assembleRelease   # → app/build/outputs/apk/release/app-release.apk
```

Sans ce fichier, le build release est signé avec la clé debug.

> ⚠️ Un APK signé avec une autre clé (par exemple un build debug d'Android Studio) ne peut pas mettre à jour la version installée : il faut d'abord la désinstaller, ce qui efface la liste (pensez à l'**exporter** avant) :
> ```bash
> adb uninstall fr.svpro.caddyscan
> ```

---

## Données produits

Les informations sont issues de la base **[Open Food Facts](https://world.openfoodfacts.org)**, un projet collaboratif et libre distribué sous licence **Open Database License (ODbL)**.

L'application interroge l'endpoint public :
```
GET https://world.openfoodfacts.org/api/v0/product/{barcode}.json
```

---

## Licence

Ce projet est distribué sous licence **GNU Affero General Public License v3.0 (AGPL-3.0)**.

> Toute modification du code source doit être rendue publique, y compris dans le cadre d'un déploiement réseau.

Texte complet : https://www.gnu.org/licenses/agpl-3.0.html

---

## Auteur

**Samuel Vermeulen**  
Consultant Informatique & Internet  
[SV Pro](https://samuel.vermeulen.pro)
