# Détail : badge de statut et jours restants (Malek, US-11 / US-09)

Base : `feature/US-18-arabe-rtl`. Branche courte : remplit la zone réservée `slot_days_status` de l'écran de détail.
- Jours restants : mêmes textes que la liste (`row_days_left`, `row_due_today`, `row_overdue`).
- Badge : `StatusBadge.bind` (couleur et libellé), statut calculé par `DefaultExpirationCalculator`, jamais stocké (RM-03).

## Vérifié
Compilation Gradle. Rendu réel (Robolectric) en arabe, état "Active", 200 jours.
## Non vérifié
Rendu des états Aujourd'hui, Bientôt et Expiré dans le détail (même code que la liste). Appareil réel. Changement de date à minuit sans recréer l'écran.
