# US-09 Consulter, modifier et supprimer un élément (Malek)

Branche feature/US-09-detail-modif-suppr, EMPILEE sur feature/US-07-ajout-element (elle modifie le formulaire de US-07). Fusionner US-07 d'abord.

## Contenu
- `ui/items/ItemDetailFragment` + `ItemDetailViewModel` + `fragment_item_detail.xml` : toutes les informations de l'élément, zones réservées `slot_days_status` (US-11) et `slot_renewal_link` (US-16), bouton Modifier (navigation vers `itemFormFragment` avec `itemId`), suppression avec boîte de dialogue de confirmation, `ReminderPlanner.cancel(itemId)`, retour à la liste.
- `ui/items/ItemFormFragment` / `ItemFormViewModel` : mode modification quand l'argument `itemId` est présent (même formulaire, mêmes validations). `saveEdit` met `updatedAt` à jour, remet `renewalStarted` à false si la date change, puis appelle `ReminderPlanner.schedule` (F-32).
- `domain/ItemEditor` : fusion d'une modification sans toucher à l'objet reçu de Room ; conserve id, userId, createdAt et tous les champs non édités. `ItemEditorTest` : 5 tests.
- `strings_item_detail.xml` (noms préfixés item_detail_).
- Correction dans US-07 (commit séparé) : la date est lue depuis le champ, pas d'une variable perdue à la rotation.

## Vérifié
- `ItemEditorTest` et `ItemValidatorTest` : 17 tests OK, hors Gradle (Java 11, JUnit 4.13.2), avec des classes factices pour les annotations Room.
- `ItemFormViewModel` et `ItemDetailViewModel` : contrôle de types avec des classes factices androidx (compile).
- XML : syntaxe vérifiée ; tous les textes référencés existent, aucun doublon de nom.

## NON vérifié
Pas de SDK Android ni de Gradle ici : fragments, layouts et fabrique non compilés ni lancés. La CI d'Arij le fera. Le test manuel 09.7 (modifier le nom puis la date, supprimer puis vérifier la liste, rotation, deux comptes) reste à faire sur émulateur.

## Limites et points à convenir avec Arij
- Lecture : `ItemRepository.observeById` renvoie un LiveData, sans canal d'erreur. Une valeur null est traitée comme « introuvable » (message et retour). Une vraie erreur de lecture Room n'est pas distinguée (09.6 couvert à moitié pour la lecture) ; écriture et suppression gèrent les erreurs.
- Boutons « Ajouter » (liste, tableau de bord) et ouverture du détail depuis la liste : à câbler avec US-08 (`itemDetailFragment` avec `itemId`).
- Jours restants et statut dans le détail (11.7) : le badge est dans la branche feature/US-11-statut ; à brancher dans `slot_days_status` après sa fusion.
- Identifiant utilisateur de test dans `ItemViewModelFactory` (voir notes US-07).
