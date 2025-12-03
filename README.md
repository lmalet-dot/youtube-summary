# Application Android - Résumé YouTube

Une application Android simple et rapide qui permet de résumer n'importe quelle vidéo YouTube en texte structuré avec points clés, directement sur votre téléphone, dans n'importe quelle langue.

## Fonctionnalités

- ✅ Saisie d'URL YouTube via champ de texte
- ✅ Partage direct depuis l'application YouTube
- ✅ Extraction automatique de la transcription YouTube
- ✅ Génération de résumé structuré avec ChatGPT
- ✅ Support multilingue (11 langues)
- ✅ Interface minimaliste et intuitive
- ✅ Copie du résumé dans le presse-papiers

## Configuration

### 1. Clé API OpenAI (Optionnel mais recommandé)

Pour utiliser ChatGPT pour générer les résumés, vous devez configurer votre clé API OpenAI :

1. Obtenez une clé API sur [OpenAI Platform](https://platform.openai.com/api-keys)
2. Ouvrez le fichier `app/src/main/java/com/youtubesummary/app/SummaryRepository.kt`
3. Remplacez `YOUR_OPENAI_API_KEY_HERE` par votre clé API

**Note:** Si vous n'ajoutez pas de clé API, l'application utilisera un résumé simple basé sur les premières phrases de la transcription.

### 2. Compilation

```bash
# Cloner ou télécharger le projet
cd youtube-summary-app

# Ouvrir avec Android Studio
# Ou compiler avec Gradle
./gradlew assembleDebug
```

## Utilisation

1. **Ouvrir l'application**
2. **Coller une URL YouTube** dans le champ de texte, ou
3. **Partager depuis YouTube** : Dans l'app YouTube, appuyez sur "Partager" et sélectionnez "Résumé YouTube"
4. **Choisir la langue** du résumé dans le menu déroulant
5. **Appuyer sur "Résumer"**
6. **Le résumé s'affiche** avec les points clés structurés
7. **Copier le résumé** en appuyant sur le bouton "Copier"

## Structure du projet

```
youtube-summary-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/youtubesummary/app/
│   │   │   ├── MainActivity.kt          # Activité principale
│   │   │   ├── SummaryViewModel.kt      # ViewModel pour la logique métier
│   │   │   └── SummaryRepository.kt    # Repository pour API et extraction
│   │   ├── res/
│   │   │   ├── layout/activity_main.xml # Interface utilisateur
│   │   │   └── values/                  # Ressources (strings, colors, etc.)
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Technologies utilisées

- **Kotlin** - Langage de programmation
- **Android Jetpack** - ViewModel, LiveData
- **Material Design Components** - Interface utilisateur moderne
- **OkHttp** - Client HTTP pour les requêtes réseau
- **Coroutines** - Programmation asynchrone
- **OpenAI API** - Génération de résumés avec ChatGPT

## Limitations

- L'extraction de transcription fonctionne uniquement pour les vidéos avec sous-titres disponibles
- Certaines vidéos peuvent ne pas avoir de transcription disponible
- L'utilisation de l'API OpenAI nécessite une clé API valide (avec crédits)

## Licence

Application gratuite sans publicité.

## Support

Pour toute question ou problème, veuillez ouvrir une issue sur le dépôt du projet.

