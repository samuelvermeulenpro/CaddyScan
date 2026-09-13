# CaddyScan

> Application Android de scan et gestion de produits — **SV Pro**  
> Samuel Vermeulen · Consultant Informatique & Internet

---

## Présentation

**CaddyScan** est une application Android permettant de scanner le code-barres d'un produit, de récupérer automatiquement ses informations depuis la base collaborative **Open Food Facts**, puis de constituer et gérer une liste personnelle de produits. Les produits peuvent être organisés par groupes, édités manuellement, illustrés par une photo, et sauvegardés au format JSON pour être transférés sur un autre appareil.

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

### À propos
- Logo SV Pro, version, auteur
- Mention de la licence AGPL-3.0 avec lien vers le texte officiel
- Liste complète des bibliothèques open source avec liens

---

## Captures d'écran

| Liste groupée | Fiche produit | Ajout manuel |
|:---:|:---:|:---:|
| *(à compléter)* | *(à compléter)* | *(à compléter)* |

---

## Stack technique

| Composant | Librairie | Version |
|---|---|---|
| Langage | Java | 1.8 |
| SDK minimum | Android 9 (API 28) | — |
| SDK cible | Android 14 (API 34) | — |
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
        ├── values/                        # Couleurs, thèmes, strings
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
- Android Studio Hedgehog (2023.1.1) ou supérieur
- JDK 8+
- Appareil ou émulateur Android 9+ (API 28+) avec caméra

### Étapes

```bash
# 1. Extraire le projet
unzip CaddyScan.zip -d CaddyScan

# 2. Ouvrir dans Android Studio
#    File → Open → dossier CaddyScan

# 3. Synchroniser Gradle (automatique à l'ouverture)

# 4. Lancer sur un appareil connecté
#    Run → Run 'app'  (Maj+F10)
```

> ⚠️ En cas de mise à jour depuis une version précédente, désinstaller d'abord l'ancienne version :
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
[SV Pro](https://svpro.fr)
