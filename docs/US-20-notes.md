# US-20 Filtrer et trier la liste (Malek)

Base : `feature/US-09-detail-modif-suppr`, avec les commits de US-11 et US-12 repris par cherry-pick (la liste a besoin de `Categories` de US-07 et de `ItemRowAdapter` de US-12). A la fusion, git reconnaît les changements identiques.

## Contenu
- `domain/ItemListQuery` et `ItemListFilter` : catégorie, statut, tri croissant (défaut) ou décroissant, combinables. 12 tests.
- `ui/items/ItemListViewModel` : l'état des filtres vit dans le ViewModel, donc survit à la rotation. Deux états distincts : aucun élément (`isEmptyList`) et aucun résultat pour ces filtres (`isNoMatch`, bouton « Effacer les filtres »).
- `ItemListFragment` et `fragment_item_list.xml` : chips de catégories (RM-09) et de statuts, bouton de tri, liste.
- Emplacement `slot_search` pour la recherche d'Arij (US-22). Le ViewModel a déjà `setNameContains(texte)` : son champ doit seulement appeler cette méthode.

## Lien avec US-08 (liste d'Arij, pas encore sur develop)
Cette branche contient une liste minimale pour que les filtres fonctionnent de bout en bout. Si Arij fusionne US-08 d'abord : garder son fragment, reprendre la barre de filtres du layout (chips + bouton de tri) et `ItemListViewModel`. Conflit probable sur `ItemListFragment` et `fragment_item_list.xml`, à régler à la main (guide 20.1 : pull request courte).

## Non vérifié
- Pas de SDK Android ni Gradle : UI non compilée. Les tests du domaine passent hors Gradle, le ViewModel passe le type-check avec des classes factices.
- Rotation et fluidité avec 200 éléments non testées sur appareil.
- Temporaire : `ItemListViewModelFactory` utilise l'identifiant de test.
