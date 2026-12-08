# US-16 Fiche de renouvellement (Malek)

Branche empilée sur `feature/US-13-catalogue-types` (donc US-09 et US-07). Ordre de fusion : US-07, US-09, US-13, US-16.

## Contenu
- `GuideFragment` : pièces à fournir, étapes numérotées, lieu, coût et durée indicatifs, lien officiel (ACTION_VIEW), date de vérification, mention « informations indicatives » (RM-15).
- `catalog/GuideFreshness` : avertissement renforcé si la fiche n'est pas vérifiée (date absente, illisible ou future) ou vérifiée il y a plus de 12 mois. 5 tests.
- Trois cas sans écran vide : fiche présente, type du catalogue sans fiche, « Autre ».
- Bouton « Voir la fiche de renouvellement » dans le détail (emplacement `slot_renewal_link` de US-09). Emplacement `slot_checklist` réservé pour US-17.
- `GuideViewModel` et sa fabrique (identifiant de test temporaire, comme US-07).

## Dépend d'Arij
- Les fiches (champ `guide` de `documents_tn.json`) sont écrites par Arij (US-27). Tant qu'elles sont vides, l'écran affiche « Pas encore de fiche pour ce type ». Rien n'est inventé.
- Navigation depuis la notification de démarrage (16.6) : à brancher par Arij (US-15) avec `guideFragment` et l'argument `itemId`.

## Non fait
- Textes arabes des étapes (16.8) : le schéma actuel n'a pas de champ `ar`. A décider avec Arij ; les titres suivent déjà la langue.

## Vérifié
- Compilé avec Gradle (JDK 21, SDK 36). Rendu réel via Robolectric (fiche complète, fiche ancienne avec avertissement, type sans fiche, « Autre »), avec une fiche d'essai locale non publiée.
## Non vérifié
- Test sur appareil, ouverture réelle du lien, lecture en arabe (droite à gauche).
