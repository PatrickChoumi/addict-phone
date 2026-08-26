# AddictPhone

Application Android **personnelle** (sideloadee via adb, jamais publiee sur le Play Store)
qui affiche un ecran de friction avant de laisser acceder a une app ciblee.

L'objectif est de casser l'automatisme, pas de rendre l'acces impossible.

## Build

Prerequis : Android Studio (ou un SDK Android avec la plateforme 35 et les build-tools 35).

```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Avancement

| Etape | Contenu | Etat |
|-------|---------|------|
| 1 | Projet de base + onboarding des autorisations | fait |
| 2 | Service d'accessibilite (detection) | a faire |
| 3 | Ecran de friction (overlay) | a faire |
| 4 | Configuration des apps ciblees (Room) | a faire |
| 5 | Device Admin (friction au desinstall) | a faire |
| 6 | Fiabilite (foreground service, batterie, OEM) | a faire |
| 7 | Statistiques | a faire |

## Structure

```
app/src/main/java/com/patrickchoumi/addictphone/
  AddictPhoneApp.kt          Application, futur point d'ancrage de Room + du service
  MainActivity.kt            Lance l'onboarding, gere les Intents vers les Reglages
  permissions/
    AppPermission.kt         Les 6 autorisations, avec leur justification
    SystemPermissions.kt     Lecture de l'etat reel + Intent vers le bon ecran systeme
  ui/onboarding/
    OnboardingScreen.kt      Une carte par autorisation, relue a chaque ON_RESUME
  ui/theme/Theme.kt          Theme Material 3
```
