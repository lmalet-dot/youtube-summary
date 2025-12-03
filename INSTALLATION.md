# Guide d'installation

## Prérequis

- Android Studio Hedgehog (2023.1.1) ou plus récent
- JDK 17 ou plus récent
- Android SDK avec API Level 24 minimum
- Une clé API OpenAI (optionnel mais recommandé)

## Étapes d'installation

### 1. Cloner ou télécharger le projet

```bash
# Si vous utilisez Git
git clone <repository-url>
cd youtube-summary-app

# Ou téléchargez et extrayez le projet
```

### 2. Ouvrir le projet dans Android Studio

1. Lancez Android Studio
2. Sélectionnez "Open an Existing Project"
3. Naviguez vers le dossier `youtube-summary-app`
4. Cliquez sur "OK"

### 3. Configurer la clé API OpenAI (Recommandé)

1. Obtenez une clé API sur [OpenAI Platform](https://platform.openai.com/api-keys)
2. Ouvrez le fichier `app/src/main/java/com/youtubesummary/app/Config.kt`
3. Remplacez `YOUR_OPENAI_API_KEY_HERE` par votre clé API :

```kotlin
const val OPENAI_API_KEY = "sk-votre-cle-api-ici"
```

**Note de sécurité :** Pour la production, considérez utiliser :
- `BuildConfig` avec des variables d'environnement
- Un fichier de configuration local non versionné
- Un service backend pour gérer les appels API

### 4. Synchroniser Gradle

Android Studio devrait synchroniser automatiquement. Si ce n'est pas le cas :
- Cliquez sur "Sync Now" dans la barre de notification
- Ou allez dans `File > Sync Project with Gradle Files`

### 5. Générer les icônes de l'application (Optionnel)

1. Clic droit sur `app/src/main/res`
2. Sélectionnez `New > Image Asset`
3. Configurez votre icône personnalisée
4. Cliquez sur "Next" puis "Finish"

### 6. Compiler et exécuter

#### Sur un appareil physique :

1. Activez le mode développeur sur votre téléphone Android
2. Activez le débogage USB
3. Connectez votre téléphone à l'ordinateur
4. Dans Android Studio, cliquez sur le bouton "Run" (▶️)
5. Sélectionnez votre appareil dans la liste

#### Sur un émulateur :

1. Créez un émulateur via `Tools > Device Manager`
2. Lancez l'émulateur
3. Cliquez sur "Run" dans Android Studio
4. Sélectionnez l'émulateur

### 7. Générer un APK

Pour créer un fichier APK installable :

```bash
# APK de débogage
./gradlew assembleDebug

# APK de release (nécessite une signature)
./gradlew assembleRelease
```

L'APK sera généré dans : `app/build/outputs/apk/`

## Dépannage

### Erreur de synchronisation Gradle

- Vérifiez votre connexion Internet
- Vérifiez que vous utilisez la bonne version de Gradle
- Essayez `File > Invalidate Caches / Restart`

### Erreur de compilation

- Vérifiez que tous les SDK sont installés
- Vérifiez la version de Kotlin dans `build.gradle.kts`
- Nettoyez le projet : `Build > Clean Project`

### L'application ne trouve pas les transcriptions

- Vérifiez votre connexion Internet
- Certaines vidéos n'ont pas de transcription disponible
- Essayez avec différentes vidéos YouTube

### Erreur avec l'API OpenAI

- Vérifiez que votre clé API est correcte
- Vérifiez que vous avez des crédits disponibles sur votre compte OpenAI
- L'application fonctionnera avec un résumé simple si la clé API n'est pas configurée

## Structure des fichiers importants

```
youtube-summary-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/youtubesummary/app/
│   │   │   ├── MainActivity.kt          # Interface principale
│   │   │   ├── SummaryViewModel.kt      # Logique métier
│   │   │   ├── SummaryRepository.kt     # Appels API
│   │   │   └── Config.kt                # Configuration (clé API)
│   │   ├── res/
│   │   │   └── layout/activity_main.xml # Interface utilisateur
│   │   └── AndroidManifest.xml          # Configuration app
│   └── build.gradle.kts                 # Dépendances
└── build.gradle.kts                     # Configuration projet
```

## Support

Pour toute question ou problème, consultez le README.md principal ou ouvrez une issue.

