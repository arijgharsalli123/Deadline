# US-18 Arabe et droite à gauche (Malek)

Base : `feature/US-17-checklist-demarche`, avec les commits de US-11, US-12 et US-20 repris par cherry-pick pour que la traduction couvre tous les écrans de Malek. A la fusion, git reconnaît les changements identiques.

## Contenu
- `res/values-ar/strings.xml` : tous les textes de l'interface (ceux d'Arij dans `strings.xml` et ceux des écrans de Malek), y compris les pluriels arabes (zéro, un, deux, quelques, beaucoup, autre). Contrôle fait : aucun nom manquant ni en trop par rapport à `values/`.
- `LocaleHelper` (`AppCompatDelegate.setApplicationLocales`), service `AppLocalesMetadataHolderService` dans le manifeste (pour garder la langue avant Android 13).
- Sélecteur de langue (français, العربية) dans `SettingsFragment`. Le choix est enregistré dans `UserSettings.language`, puis `ReminderPlanner.rescheduleAll(uid)` est appelé, puis la langue est appliquée (l'activité est recréée). Si l'enregistrement échoue : message, la langue ne change pas.
- `CategoryLabels` : la base garde le nom français de la catégorie comme identifiant, l'écran affiche le texte de la langue (lignes, puces de filtre, détail).
- `textDirection="firstStrong"` sur les noms saisis (lignes, détail, formulaire) : un nom arabe dans l'interface française et un nom français dans l'interface arabe se lisent dans le bon sens.
- Aucun `left`/`right` dans les layouts et le code (contrôle par recherche). `domain/Languages` : 4 tests.

## A relire
- Les traductions arabes sont de moi, à relire par une personne arabophone et par Arij (RM-15 : les fiches sont traduites à part, US-27).
- Le choix de la catégorie dans le formulaire affiche encore les noms français (la valeur enregistrée doit rester le nom français). A faire : liste avec libellés traduits et valeur française.
- Dates du formulaire et du détail : format AAAA-MM-JJ non localisé. Les dates des listes suivent la langue.
- `rescheduleAll` est un NoOp tant que le planificateur d'Arij (US-14/15) n'est pas fusionné : la recréation des rappels dans la nouvelle langue n'est pas vérifiée.
- Facteur Arij : le texte des notifications et les fiches doivent aussi avoir leurs ressources arabes.

## Vérifié
Compilé avec Gradle. Rendu réel en arabe, mise en page de droite à gauche (tableau de bord, liste, filtres, formulaire, détail, paramètres), avec Robolectric.
## Non vérifié
Appareil réel, changement de langue en direct (recréation de l'activité), persistance avant Android 13, rotation, relecture linguistique.
