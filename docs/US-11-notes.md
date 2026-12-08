# US-11 Jours restants et statut (Malek)

Partie domaine (guide 11.1 à 11.4) : `ExpirationCalculator`, `DefaultExpirationCalculator`, `ItemStatus`, tests JUnit.
Seuil « Bientôt » : `DefaultExpirationCalculator.SOON_THRESHOLD_DAYS = 30` (valeur proposée par le cahier RM-04, à valider).
Le statut n'est jamais stocké (RM-03) : `statusOf(item.expirationDate, LocalDate.now())` à l'affichage.

`ui/common/StatusBadge` : badge couleur + libellé, avec les ressources déjà présentes (status_* et on_status_*).

Pas encore fait : 11.5 (ItemUiModel) et le branchement du badge dans la liste (US-08, Arij) ; 11.7 jours restants et statut dans le détail (avec US-09).
Vérifié : les tests de `DefaultExpirationCalculatorTest` compilent et passent (Java 11, JUnit 4.13.2) hors Gradle. `StatusBadge` n'a pas été compilé (pas de SDK Android) : à vérifier dans Android Studio ou par la CI.
