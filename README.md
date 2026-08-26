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
| 2 | Service d'accessibilite (detection) | fait |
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
  ServiceLocator.kt          Singletons de process (le service demarre sans Activity)
  detection/
    AppWatcherService.kt     AccessibilityService : detecte l'app au premier plan
    ForegroundAppFilter.kt   Ecarte popups, toasts et claviers des evenements de fenetre
  data/TargetAppStore.kt     Liste des apps ciblees (SharedPreferences, Room a l'etape 4)
  friction/FrictionLauncher.kt  Point de declenchement (toast pour l'instant, overlay etape 3)
  ui/detection/
    DetectionStatusCard.kt   Diagnostic : service actif ? apps ciblees ?
```

## Debug

```
adb logcat -s AddictPhone:V
```
