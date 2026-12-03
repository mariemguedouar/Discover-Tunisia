# Plan de test sur Android

À exécuter sur un téléphone ou un émulateur (Android 8.0 / API 26 ou plus) avec l'APK `app-debug.apk`.
Cocher chaque ligne et noter les anomalies dans `docs/TASKS.md`.

## Automatisés (`./gradlew testDebugUnitTest`)
- [ ] Recherche insensible à la casse et aux accents, filtres gouvernorat/catégorie, listes vides (`SiteFilterTest`)
- [ ] Catalogue valide : ids uniques, ≥ 20 sites, ≥ 8 gouvernorats, 5 catégories, coordonnées en Tunisie, sources renseignées (`SeedCatalogTest`)

## Découverte
- [ ] Premier lancement : le catalogue s'affiche (31 sites) sans plantage
- [ ] Les images apparaissent avec Internet ; sans Internet, un visuel coloré de remplacement s'affiche
- [ ] Fiche : nom, description, image, gouvernorat, catégorie, coordonnées et sources visibles

## Recherche et filtres
- [ ] « medina » trouve « Médina de Tunis », « Médina de Sousse », etc.
- [ ] Filtre gouvernorat « Tunis » + catégorie « Culture » combinés ; « Tous les gouvernorats » le retire
- [ ] Recherche sans résultat : message + bouton « Réinitialiser » qui vide recherche et filtres

## Favoris
- [ ] Cœur depuis la liste et depuis la fiche ; l'écran Favoris se met à jour
- [ ] Fermer complètement l'application puis la rouvrir : les favoris sont conservés
- [ ] Aucun favori : message d'explication

## Itinéraires
- [ ] Créer un itinéraire ; nom vide, déjà utilisé ou > 60 caractères → message d'erreur
- [ ] Ajouter un site depuis la fiche (et depuis « Ajouter un site » dans l'itinéraire) ; doublon refusé avec message
- [ ] Monter / descendre : l'ordre change ; premier élément (monter) et dernier (descendre) désactivés
- [ ] Retirer un site : les étapes se renumérotent
- [ ] Renommer, supprimer (confirmation) ; fermer/rouvrir l'application : tout est conservé
- [ ] Partager un itinéraire : le texte contient les étapes dans l'ordre

## Carte
- [ ] Fiche → « Voir sur la carte » : marqueur au bon endroit (avec Internet)
- [ ] « Ouvrir dans une application de cartes » ouvre l'application cartographique ou le navigateur
- [ ] Itinéraire → carte : numérotation et ligne reliant les étapes dans l'ordre
- [ ] Sans Internet : bandeau « Hors ligne » sur la carte, marqueurs et tracé toujours visibles
- [ ] Premier lancement sans Internet puis activation du réseau : les photos apparaissent sans redémarrer l'application

## Divers
- [ ] Rotation de l'écran : l'état (recherche, filtres) est conservé
- [ ] Mode sombre
- [ ] Bouton Retour : comportement cohérent depuis chaque écran
