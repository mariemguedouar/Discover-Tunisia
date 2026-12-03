# Règles de collaboration

- **Un dépôt, un compte personnel par étudiant.** Chaque membre committe régulièrement avec sa propre identité Git.
- Branche principale `main` protégée par la revue : travailler sur des branches `feature/<module>-<nom>` et ouvrir une pull request relue par au moins un autre membre.
- Messages de commit courts et à l'impératif (`Ajoute le filtre par gouvernorat`).
- **Conventions de code** : Kotlin officiel (`kotlin.code.style=official`), un écran Compose par fichier dans `ui/`, accès aux données uniquement via `Repository`, pas de logique métier dans les composables.
- **Interfaces entre modules** : les écrans ne parlent qu'aux ViewModels ; les ViewModels qu'au `Repository` ; le modèle de données est défini dans `data/Entities.kt` (le modifier = prévenir l'équipe).
- Tests : toute logique pure (filtres, validation) a un test unitaire dans `app/src/test`.
- Tenir `docs/TASKS.md` à jour ; au moins un point de suivi par semaine.
- Signaler rapidement les difficultés au chef d'équipe, puis à l'enseignant si nécessaire.
