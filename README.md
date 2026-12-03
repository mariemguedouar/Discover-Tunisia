# Discover Tunisia — Guide touristique intelligent (Android)

Projet de développement mobile — ISAE de Gafsa, 3ᵉ année informatique de gestion, 2026–2027.
Application Android (Kotlin + Jetpack Compose) pour découvrir le patrimoine touristique tunisien,
rechercher des lieux selon ses préférences et préparer ses visites. **Stockage local uniquement** :
aucun serveur, aucun compte utilisateur.

## Fonctionnalités (cahier des charges)

| Module | Réalisation |
|--------|-------------|
| Découverte des sites | Liste + fiche détaillée (nom, description, image, gouvernorat, catégorie, localisation, sources) |
| Recherche et filtrage | Recherche par nom (insensible à la casse et aux accents), filtres par gouvernorat et par catégorie (Culture, Nature, Plage, Patrimoine, Désert) |
| Itinéraires personnalisés | Créer / renommer / supprimer, ajouter ou retirer des sites, réordonner (monter/descendre), sauvegarde automatique |
| Géolocalisation | Carte intégrée OpenStreetMap (osmdroid) + ouverture dans une application cartographique externe (`geo:`) ; aperçu d'un itinéraire sur la carte |
| Partage | Partage d'un site ou d'un itinéraire (texte) via la feuille de partage Android |
| Favoris | Ajout/retrait depuis la liste ou la fiche, écran dédié, conservés après fermeture de l'application |

Validation et robustesse : nom d'itinéraire obligatoire, unique et limité à 60 caractères ; ajout en double refusé ;
écrans pour listes vides, résultats de recherche vides, site introuvable, erreur de chargement du catalogue (avec « Réessayer »),
carte ou image indisponible (visuel de remplacement), absence d'application cartographique.

## Architecture

```
app/src/main/java/com/discovertunisia/app
├── DiscoverApp.kt          Application : base Room + chargement du catalogue
├── MainActivity.kt
├── data/                   Entités, DAO, base Room, Repository, SeedParser, filtres de recherche
└── ui/                     Compose : thème, navigation (AppRoot), écrans, ViewModels
```

- **MVVM** : écrans Compose → `CatalogViewModel` / `ItineraryViewModel` → `Repository` → DAO Room (SQLite).
- **Tables** : `sites`, `favorites`, `itineraries`, `itinerary_sites` (clé composite + colonne `position`, suppression en cascade).
- **Catalogue** : `app/src/main/assets/sites.json` (31 sites, 18 gouvernorats, 5 catégories) inséré au premier lancement
  (les sites déjà présents ne sont jamais écrasés, donc les favoris et itinéraires sont conservés).
- **Navigation** : 3 onglets (Découvrir, Favoris, Itinéraires) + Fiche, Carte, Détail d'itinéraire.

## Sources des données

- Descriptions : rédigées par l'équipe d'après **Wikipédia (fr)** (CC BY-SA 4.0) et **UNESCO** (whc.unesco.org) pour les classements ; la source est citée dans la fiche de chaque site.
- Images : récupérées au premier lancement (si Internet est disponible) depuis l'image principale de la page Wikipédia du site
  (Wikimedia Commons, licences libres — auteur et licence sur la page du fichier). Sans connexion, un visuel de remplacement est affiché.
- Cartes : © les contributeurs d'OpenStreetMap (tuiles chargées en ligne).
- ⚠️ Les coordonnées sont approximatives (centre du site) : à vérifier/affiner par l'équipe.

## Compiler et installer

Raccourci : `scripts/build-apk.sh` installe le SDK Android si besoin, lance les tests et construit l'APK.
Plan de test manuel sur appareil : [`docs/TESTS.md`](docs/TESTS.md).

Prérequis : Android Studio (Koala ou plus récent) ou JDK 17 + SDK Android 35.

```bash
./gradlew testDebugUnitTest      # tests unitaires
./gradlew assembleDebug          # APK : app/build/outputs/apk/debug/app-debug.apk
```

Le workflow GitHub Actions (`.github/workflows/android.yml`) exécute les tests et publie l'APK installable
comme artefact de chaque exécution (onglet **Actions** → dernière exécution → *discover-tunisia-debug-apk*).
Pour installer : copier l'APK sur le téléphone (ou `adb install app-debug.apk`) et autoriser les sources inconnues.

## Organisation de l'équipe

Voir [`docs/TASKS.md`](docs/TASKS.md) (tableau de tâches) et [`CONTRIBUTING.md`](CONTRIBUTING.md) (règles Git, conventions).

| Rôle | Périmètre indicatif |
|------|---------------------|
| Team Leader | Architecture commune, navigation, intégration, un module identifié |
| Membre 2 | Catalogue, fiches détaillées, recherche et filtres |
| Membre 3 | Itinéraires personnalisés |
| Membre 4 | Géolocalisation, favoris, tests |

## Extensions possibles

Thème sombre (déjà prévu), tuiles de carte hors ligne, glisser-déposer pour réordonner, partage d'un itinéraire, plus de sites.
