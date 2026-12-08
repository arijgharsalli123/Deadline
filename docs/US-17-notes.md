# US-17 Checklist et « démarche entamée » (Malek)

Branche empilée sur `feature/US-16-fiche-renouvellement`. Ordre de fusion : US-07, US-09, US-13, US-16, US-17.

## Contenu
- Étapes de la fiche cochables, progression « n sur total » et barre, dans `GuideFragment` (emplacement `slot_checklist`).
- `ChecklistViewModel` : chaque case est enregistrée tout de suite via `ChecklistDao.upsert` hors du thread principal. La progression est relue depuis Room, donc conservée après fermeture. La suppression d'un élément supprime sa progression (cascade déjà définie par Arij sur `ChecklistProgress`).
- Bouton « J'ai commencé la démarche » : `renewalStarted = true`, puis `ReminderPlanner.onRenewalStarted(itemId)`. Si l'écriture échoue : message d'erreur, aucun faux succès.
- `domain/ChecklistSummary` : comptage, 4 tests.
- Identifiant d'étape = `step-<position>` : ne pas réordonner les étapes d'une fiche publiée.

## A vérifier avec Arij
- `NoOpReminderPlanner` est utilisé tant que `WorkManagerReminderPlanner` (US-14/15) n'est pas fusionné : l'arrêt réel des rappels START et MAIN et le maintien de J-1 et jour J (RM-14) ne sont donc pas vérifiés.
- Changer la date remet `renewalStarted` à faux (fait en US-09) : le bouton réapparaît alors.
- Le bouton est dans l'écran de la fiche : un élément sans fiche ne peut pas être marqué « démarche entamée ». A confirmer si l'équipe veut aussi ce bouton dans le détail.
- Pas de bouton pour annuler « démarche entamée » (non demandé).

## Vérifié
Compilé avec Gradle (JDK 21, SDK 36). Rendu réel : cases cochées, « 2 sur 4 », progression relue depuis Room. 4 tests JUnit.
## Non vérifié
Fermeture et réouverture réelles de l'application, test sur appareil, rappels réels, cascade à la suppression (non testée ici).
