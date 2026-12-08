# Deadline
Application mobile Android de suivi et de renouvellement des documents personnels et des abonnements, adaptée au contexte tunisien

![build](https://github.com/arijgharsalli123/Deadline/actions/workflows/build.yml/badge.svg)

## Configuration Firebase

1. Créer un projet Firebase « deadline » (offre gratuite, sans Analytics).
2. Ajouter une application Android avec le package `com.deadline.app` et le SHA-1 de debug de la machine (`./gradlew signingReport`).
3. Activer **Authentication → E-mail/Mot de passe**.
4. Télécharger `google-services.json` et le placer dans `app/` (fichier non versionné).
5. Pour la CI : encoder le fichier en base64 et l'enregistrer dans le secret GitHub `GOOGLE_SERVICES_JSON`.

Bibliothèques : Firebase BoM 35.2.0 (firebase-auth), plugin google-services 4.6.0, Room 2.8.4, WorkManager 2.11.0, Navigation 2.9.5, Lifecycle 2.10.0.

**Décision :** Firebase sert uniquement à l'authentification. La synchronisation Cloud Firestore est hors MVP (cahier des charges, section 9.3).
