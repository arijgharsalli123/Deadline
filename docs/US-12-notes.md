# US-12 Tableau de bord (Malek)

Branche empilée sur `feature/US-11-statut` (utilise `ExpirationCalculator` et `StatusBadge`).

## Contenu
- `domain/DashboardCalculator`, `DashboardSummary` : compteurs (total, bientôt, expirés), listes courtes, bloc « À démarrer maintenant ». Sans classe Android, 8 tests.
- `ui/dashboard` : `DashboardViewModel` (LiveData Room + `refresh()` appelé dans `onStart` pour un changement de date), `DashboardFragment`, `DashboardViewModelFactory`.
- `ui/common/ItemRowAdapter`, `ItemUiModel`, `layout/item_row.xml` : ligne réutilisable (la liste US-08 pourra l'utiliser).
- Etat vide avec bouton d'ajout. Emplacement `slot_notifications_banner` réservé pour la bannière US-21 (Arij).
- Chaînes dans `strings_dashboard.xml` et `strings_rows.xml` (préfixes `dash_` et `row_`).

## Décisions à confirmer avec Arij
1. Un élément déjà expiré n'apparaît pas dans « À démarrer maintenant » (guide 12.3 : à confirmer). Un seul endroit à changer : `DashboardCalculator.shouldStartNow`.
2. « Listes courtes » = 5 éléments (`LIST_LIMIT`). Choix de l'équipe.
3. Cohérence avec les rappels (US-15) : la règle « expiration moins startLeadDays » est la même.

## Temporaire
`DashboardViewModelFactory` utilise l'identifiant de test `test-user`, comme `ItemViewModelFactory` (US-07). A remplacer quand US-05 est fusionnée.

## Non vérifié
- Pas de SDK Android ni de Gradle ici : fragment, layouts, adaptateur et fabrique ne sont pas compilés. Le CI d'Arij sera la première vraie compilation.
- `RecyclerView` est utilisé via la dépendance transitive de Material : à confirmer au build (sinon ajouter `androidx.recyclerview` dans `libs.versions.toml`).
- Tests JUnit du domaine passés hors Gradle (16 tests avec US-11). Le ViewModel a été vérifié au type-check avec des classes factices androidx.
- Mesure « 200 éléments sans lenteur » non faite. Test manuel (ajout, changement de date du téléphone, état vide, écran 360 dp) non fait.
