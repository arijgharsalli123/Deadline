[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

# Vérifier la connexion GitHub
gh auth status
if ($LASTEXITCODE -ne 0) {
    throw "Connecte-toi avec gh auth login avant de continuer."
}

# 1. Créer les 12 labels
$labels = @(
    "sprint-0","sprint-1","sprint-2","sprint-3","sprint-8",
    "prio-I","prio-M","prio-S",
    "resp-Arij","resp-Malek","bug","dette"
)

foreach ($label in $labels) {
    gh label create $label --force
    if ($LASTEXITCODE -ne 0) {
        throw "Erreur lors de la création du label $label"
    }
}

# 2. Les 27 User Stories
$stories = @(
'US-01|0|5|Arij|I|Projet Android, navigation, base Room, Dockerfile et CI|F-50, O4, section 9'
'US-03|0|2|Arij|I|Configurer Firebase (authentification)|F-01, 9.3'
'US-02|0|3|Malek|I|Maquettes des écrans 1 à 10|Section 8'
'US-04|0|3|Malek|I|Types de documents et sources officielles|F-60'
'US-05|1|5|Arij|I|Créer un compte et me connecter|F-01, F-02'
'US-06|1|2|Arij|I|Rester connecté, me déconnecter|F-02, F-03, F-04'
'US-08|1|3|Arij|I|Liste des éléments|F-11, F-24'
'US-10|1|3|Arij|I|Isolation des données par utilisateur|F-51, RM-07'
'US-07|1|5|Malek|I|Ajouter un élément avec validation|F-10, F-31, RM-01, RM-02, RM-05, RM-08, RM-09'
'US-09|1|5|Malek|I|Consulter, modifier, supprimer un élément|F-12, F-13, F-14, F-32'
'US-14|2|8|Arij|I|Rappel avant l échéance, application fermée|F-30 à F-33, RM-06'
'US-15|2|3|Arij|I|Rappel moment de démarrer|F-62, RM-13'
'US-24|2|3|Arij|M|Supprimer mon compte|F-06, RM-10'
'US-11|2|3|Malek|I|Jours restants et statut|F-20, F-21, RM-03 à RM-05'
'US-12|2|5|Malek|I|Tableau de bord|F-22, F-35'
'US-13|2|5|Malek|I|Choisir un type tunisien, pré-remplissage|F-60, F-61, F-70'
'US-20|2|3|Malek|M|Filtrer et trier la liste|F-23, F-24'
'US-21|3|5|Arij|I|Permission refusée, rappels rattrapés et après redémarrage|F-34, F-35, F-36'
'US-27|3|5|Arij|I|Rédiger et vérifier les six fiches|F-63, F-67, RM-15'
'US-22|3|2|Arij|S|Rechercher un élément par nom|F-25'
'US-23|3|2|Arij|M|Réinitialiser mon mot de passe|F-05'
'US-16|3|5|Malek|I|Fiche de renouvellement|F-63, F-67, RM-15'
'US-17|3|3|Malek|M|Checklist et démarche entamée|F-64, F-65, F-66, RM-14'
'US-18|3|5|Malek|M|Arabe et droite à gauche|F-68, F-69'
'US-19|8|3|Arij|M|Paramètres : notifications, rappel par défaut, heure|F-40, F-41'
'US-26|8|5|Arij|I|Rapport, captures, démonstration, APK signé|Section 16'
'US-25|8|5|Malek|I|Tests de bout en bout, checklist Done|Sections 14, 15, 15.1'
)

if ($stories.Count -ne 27) {
    throw "Le nombre de User Stories est incorrect."
}

# 3. Créer les issues
foreach ($line in $stories) {
    $f = $line.Split('|')

    $body = @(
        "**Responsable :** $($f[3])"
        "**Points :** $($f[2])"
        "**Sprint :** $($f[1])"
        "**Priorité :** $($f[4])"
        "**Exigences :** $($f[6])"
        ""
        "Critères d'acceptation : voir le guide Scrum, story $($f[0])."
        ""
        "Fait quand : critères vérifiés + Definition of Done."
    ) -join "`n"

    $title = "{0} - {1}" -f $f[0], $f[5]

    gh issue create --title $title --body $body `
        --label "sprint-$($f[1])" `
        --label "prio-$($f[4])" `
        --label "resp-$($f[3])"

    if ($LASTEXITCODE -ne 0) {
        throw "Erreur lors de la création de $($f[0])"
    }
}

Write-Host "Termine : 12 labels et 27 issues traites." -ForegroundColor Green
