# US-13 Choisir un type tunisien et pré-remplir (Malek)

Branche empilée sur `feature/US-09-detail-modif-suppr` (donc sur US-07), car elle modifie le formulaire que US-09 modifie aussi : évite un conflit de fusion. Ordre de fusion conseillé : US-07, US-09, US-13.

## Contenu
- `assets/catalog/documents_tn.json` : les dix types de US-04 (code, nameFr, nameAr, category, defaultReminderDays, startLeadDays, validityYears, guide). `startLeadDays` vient du tableau de `docs/catalogue-sources.md` (section 3). `validityYears` est null partout (non vérifié, RM-12). `guide` est null partout : les fiches sont écrites par Arij (US-27).
- `catalog/` : `DocumentType`, `RenewalGuide` (champs de la section 10.2 : requiredDocs, steps, where, costNote, durationNote, officialUrl, verifiedAt), `CatalogParser`, `MiniJson`, `CatalogSearch`, `CatalogRepository` (lecture une fois hors thread principal, gardée en mémoire).
- `ui/guide/TypePickerFragment` : liste, recherche (sans casse ni accents, français ou arabe), option « Autre ». Renvoie le code au formulaire par FragmentResult.
- Formulaire : bouton « Choisir un type tunisien », pré-remplit nom, catégorie, délai de rappel et délai de démarrage (champ facultatif modifiable). `documentTypeId` et `startLeadDays` sont enregistrés. « Autre » laisse `documentTypeId` vide.
- 16 tests (lecture, champ manquant, valeur nulle, JSON invalide, doublon, fichier réel, recherche).

## Choix à valider
1. `MiniJson` : lecteur JSON maison, pour ne pas toucher à `build.gradle` d'Arij et pour que le test tourne sans Android (org.json n'existe pas dans les tests locaux). Si Arij préfère Gson ou org.json, seul `CatalogParser` change.
2. Un type sans code, nom français ou catégorie est ignoré, les autres restent utilisables. Si tout le fichier est illisible, « Autre » reste utilisable.
3. `defaultReminderDays` (30 pour CIN, passeport, carte de séjour, assurance santé, visa ; 14 pour les autres) est une proposition à valider : le guide ne donne pas de valeur. Seuls 1, 3, 7, 14, 30 sont acceptés par le formulaire.
4. Noms arabes (`nameAr`) : traduction à relire par Arij et Melek (US-27.7). Les fiches arabes (champ `ar`) ne sont pas dans ce schéma, à décider avec Arij.
5. Le choix du type et le délai de démarrage ne sont pas modifiables dans l'écran de modification (US-09, `ItemEditor` ne les gère pas). A ajouter si l'équipe le veut : RM-12 dit que l'utilisateur peut modifier le délai.
6. Mise à jour du nom : le nom du type remplace le nom saisi quand on choisit un type.

## Non vérifié
- Pas de SDK Android ni Gradle : fragment, layouts, adaptateur et accès aux assets ne sont pas compilés. Le CI d'Arij sera la première vraie compilation.
- Tests JUnit exécutés hors Gradle (16 tests passent). Test manuel (type du catalogue, « Autre », recherche, modification avant enregistrement, rotation, arabe) non fait.
- Cahier v3.1 (F-60, F-61, F-70, section 10.2) non lu : je n'ai que v2.0 et les guides.
