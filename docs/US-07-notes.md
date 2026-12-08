# US-07 Ajouter un élément avec validation (Malek)

Branche feature/US-07-ajout-element, à partir de develop (squelette US-01 et Firebase US-03 d'Arij).

## Contenu
- `domain/ItemValidator`, `Categories`, `ItemType` : RM-01, RM-02, RM-05, RM-08, RM-09, sans classe Android. Date AAAA-MM-JJ stricte ; date passée acceptée ; date du jour = avertissement.
- `reminders/ReminderPlanner` + `NoOpReminderPlanner` : contrat du guide 2.4 (implémentation réelle : Arij, US-14).
- `ui/items/ItemFormViewModel`, `SaveState` : états chargement, succès, erreur de champ, erreur de stockage ; utilise `ItemRepository.insert` (le userId est rempli par le Repository) puis `ReminderPlanner.schedule`.
- `ui/items/ItemFormFragment`, `res/layout/fragment_item_form.xml` (remplace le texte provisoire), `res/values/strings_item_form.xml` (noms préfixés item_form_ pour éviter les doublons).
- `ui/items/ItemViewModelFactory` : construit le Repository et le planificateur NoOp.
- `ItemValidatorTest` : 12 tests JUnit.

## A savoir
- `ItemViewModelFactory` utilise un identifiant utilisateur de TEST (`"test-user"`), comme le prévoit le guide jusqu'à la fin de US-05. A remplacer par l'implémentation Firebase de `UserIdProvider`.
- Navigation : le bouton d'ajout vers `itemFormFragment` n'est pas câblé (liste et tableau de bord sont encore des écrans provisoires, US-08).
- Délais de rappel 1, 3, 7, 14, 30 : liste du guide ; le cahier F-31 dit « exemples ».
- Choix du type depuis le catalogue (pré-remplissage) : US-13. Arabe : US-18.

## Vérifié
- `ItemValidatorTest` : compilé et exécuté hors Gradle (Java 11, JUnit 4.13.2) : 12 tests OK.
- `ItemFormViewModel` : contrôle de types avec des classes factices androidx (compile). Pas de test.
- XML : syntaxe et références de textes vérifiées.

## NON vérifié
Pas de SDK Android ni de Gradle dans l'environnement de travail : le fragment, le layout, la fabrique et le build complet n'ont pas été compilés ni lancés. La CI GitHub Actions d'Arij les compilera à la pull request. Le test manuel 07.9 (champs vides, nom trop long, date passée, date du jour, mode avion) reste à faire sur émulateur.
