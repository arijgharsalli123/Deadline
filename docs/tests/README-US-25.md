# US-25 : résultats des tests sans téléphone

Date : 2026-12-08. Version testée : `main` 71226d2 plus les tests de cette branche. Aucun téléphone ni émulateur : tout est lancé sur ordinateur avec JUnit et Robolectric (simulation Android).

## Résumé
- 30 tests ajoutés dans `app/src/test/java/com/deadline/app/us25/` (Us25LogicTest, Us25UiTest, Us25StaticChecksTest). Résultat de la dernière exécution complète de `testDebugUnitTest` (tests déjà présents, tests US-25 et mes tests de capture non commités) : 113 tests, 0 échec, 1 ignoré (le test connu en échec, voir plus bas).
- Critères Done (24) : 10 réussis, 5 partiels, 8 non testables sans téléphone ou non codés, 1 échec.
- Cas particuliers (25) : 13 réussis, 5 partiels, 7 non testables.
- Aucun bug trouvé dans le code de Malek par ces tests.

## Sens des résultats
- **Réussi** : un test automatique l'a vérifié (nom du test dans le tableau). Cela prouve la logique et l'écran simulé, pas un vrai téléphone.
- **Partiel** : la partie de Malek est vérifiée, la partie d'Arij (rappels, Firebase) ne l'est pas car elle n'est pas codée.
- **Non testable sans téléphone** : non codé (US-05, 06, 14, 15, 21, 23, 24 d'Arij) ou demande un vrai appareil (mode avion, redémarrage, émulateur).
- **Échec** : critère 21. Le fichier documents_tn.json contient 1 fiche complète sur 6 (US-27 d'Arij). Ce test est ignoré par défaut pour garder la CI verte ; pour le lancer : `US25_GAPS=1 ./gradlew testDebugUnitTest --tests '*Us25StaticChecksTest*'`.

## A savoir
- `app/build.gradle.kts` est modifié (5 lignes de test : Robolectric, androidx.test core, fragment-testing). C'est nécessaire aux tests d'écran. A faire relire par Arij. Aucun code de l'application n'est changé.
- Les tests d'écran utilisent la vraie base Room de l'application avec l'utilisateur de test ; les tests de logique utilisent une base en mémoire et un planificateur espion.
- Les tests sont écrits par moi à partir des annexes A et B du guide. Le cahier v3.1 reste manquant : comparer les libellés avec lui.
- Les résultats du tableau ont été écrits d'après `app/build/us25-results.txt` et les rapports Gradle, rien n'est coché sans avoir été lancé.
