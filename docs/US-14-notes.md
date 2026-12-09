# US-14 — Rappels locaux d'échéance

## Implémentation

- `ReminderDateCalculator` calcule `expirationDate - reminderDays` à l'heure `UserSettings.reminderTime`, dans le fuseau local. L'heure `09:00` n'est utilisée que si aucune heure n'est définie.
- `WorkManagerReminderPlanner` programme une exécution unique pour le prochain rappel de l'utilisateur. Après traitement, `ReminderWorker` recherche les rappels dus et programme le prochain; il n'utilise pas de travail périodique.
- Chaque Worker vérifie l'UID Firebase actif, lit exclusivement les éléments Room de cet UID et relit chaque élément avant d'envoyer sa notification.
- `SentReminderStore` sépare les marques par utilisateur, élément, type et date de rappel. Une nouvelle date supprime uniquement l'ancienne marque correspondante; une suppression annule le travail, la notification et les marques de l'élément.
- Les notifications utilisent le canal `deadline_reminders`, un identifiant déterministe et un `PendingIntent` immuable vers le détail. L'UID est vérifié à l'ouverture du détail.
- Le type `MAIN` est implémenté. `START`, `DAY_BEFORE`, `DAY_OF` et le comportement de `onRenewalStarted` restent réservés à US-15.
- Le bouton de test est disponible uniquement dans les builds debug et ne crée ni ne modifie d'élément.

## Permission Android et limites

`POST_NOTIFICATIONS` est déclarée, mais aucun dialogue de permission n'est déclenché dans US-14. Sur Android 13 et ultérieur, l'utilisateur doit autoriser les notifications dans les paramètres Android jusqu'à l'implémentation du flux de permission prévu en US-21. Si les notifications sont refusées à l'heure prévue, le rappel n'est pas marqué comme envoyé; l'application replanifie les échéances au prochain démarrage ou retour au premier plan.

WorkManager conserve les tâches lors d'un redémarrage normal de l'appareil, mais Android suspend le travail après un arrêt forcé de l'application. À la prochaine ouverture, les rappels manqués non expirés sont rattrapés. L'heure d'exécution n'est pas exacte: Android peut retarder le travail.

## Vérifications US-14

- Tests JVM: calcul de la date, changement de fuseau/DST, rattrapage, anti-doublon, changement de date, suppression, isolation de compte et identifiants déterministes.
- Vérification de l'application: installation et ouverture sur l'émulateur API 36; `MainActivity` reste active sans erreur fatale.
- Les builds debug et release et les tests instrumentés sont validés par les commandes du rapport de livraison.
- L'envoi réel d'une notification et l'ouverture du détail depuis celle-ci restent à valider après activation de la permission sur un appareil ou émulateur.
