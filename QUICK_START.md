# Guide de démarrage rapide - Android Studio

## 🚀 Étapes pour ouvrir le projet dans Android Studio

### 1. Ouvrir le projet
1. Lancez **Android Studio**
2. Cliquez sur **"Open"** ou **"File > Open"**
3. Naviguez vers le dossier `youtube-summary-app`
4. Sélectionnez le dossier et cliquez sur **"OK"**

### 2. Attendre la synchronisation Gradle
- Android Studio va automatiquement :
  - Télécharger Gradle si nécessaire
  - Synchroniser les dépendances
  - Indexer le projet
- ⏳ Cela peut prendre 5-10 minutes la première fois

### 3. Configurer la clé API OpenAI (Optionnel mais recommandé)
1. Ouvrez le fichier : `app/src/main/java/com/youtubesummary/app/Config.kt`
2. Remplacez `YOUR_OPENAI_API_KEY_HERE` par votre clé API
3. Obtenez une clé sur : https://platform.openai.com/api-keys

### 4. Vérifier que tout est prêt
- ✅ Aucune erreur rouge dans le projet
- ✅ Le bouton "Sync Now" n'apparaît plus
- ✅ Les fichiers Kotlin sont reconnus (coloration syntaxique)

### 5. Lancer l'application

#### Option A : Sur un appareil physique
1. Activez le **mode développeur** sur votre téléphone Android
2. Activez le **débogage USB**
3. Connectez votre téléphone à l'ordinateur
4. Cliquez sur le bouton **▶️ Run** (ou `Shift+F10`)
5. Sélectionnez votre appareil dans la liste

#### Option B : Sur un émulateur
1. Cliquez sur **Tools > Device Manager**
2. Cliquez sur **"Create Device"**
3. Choisissez un appareil (ex: Pixel 5)
4. Téléchargez une image système (ex: API 34)
5. Cliquez sur **"Finish"**
6. Lancez l'émulateur
7. Cliquez sur **▶️ Run** dans Android Studio

## ⚠️ Problèmes courants

### Erreur "Gradle sync failed"
- Vérifiez votre connexion Internet
- Allez dans `File > Invalidate Caches / Restart`
- Cliquez sur "Invalidate and Restart"

### Erreur "SDK not found"
- Allez dans `Tools > SDK Manager`
- Installez **Android SDK Platform 34**
- Installez **Android SDK Build-Tools**

### L'application ne compile pas
- Vérifiez que vous avez **JDK 17** ou plus récent
- Allez dans `File > Project Structure > SDK Location`
- Vérifiez que le JDK est configuré

## 📱 Tester l'application

1. **Ouvrir l'app** sur votre appareil/émulateur
2. **Coller une URL YouTube** dans le champ
   - Exemple : `https://www.youtube.com/watch?v=dQw4w9WgXcQ`
3. **Choisir la langue** du résumé
4. **Cliquer sur "Résumer"**
5. **Attendre** que le résumé s'affiche

## 🎯 Fonctionnalités à tester

- ✅ Coller une URL YouTube
- ✅ Partager depuis l'app YouTube (bouton Partager)
- ✅ Générer un résumé dans différentes langues
- ✅ Copier le résumé dans le presse-papiers

## 📝 Notes importantes

- L'application fonctionne **sans clé API** mais avec un résumé simple
- Pour un résumé de qualité avec ChatGPT, configurez votre clé API
- Certaines vidéos peuvent ne pas avoir de transcription disponible
- Assurez-vous d'avoir une connexion Internet active

## 🆘 Besoin d'aide ?

Consultez les fichiers :
- `README.md` - Documentation complète
- `INSTALLATION.md` - Guide d'installation détaillé

