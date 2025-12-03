# Guide de dépannage

## Erreur "Default Activity not found"

### Solution 1 : Synchroniser Gradle
1. Dans Android Studio, allez dans **File > Sync Project with Gradle Files**
2. Attendez que la synchronisation se termine
3. Essayez de relancer l'application

### Solution 2 : Nettoyer et reconstruire
1. Allez dans **Build > Clean Project**
2. Attendez que le nettoyage se termine
3. Allez dans **Build > Rebuild Project**
4. Relancez l'application

### Solution 3 : Invalider le cache
1. Allez dans **File > Invalidate Caches / Restart**
2. Cochez toutes les options
3. Cliquez sur **Invalidate and Restart**
4. Attendez qu'Android Studio redémarre
5. Relancez l'application

### Solution 4 : Vérifier la configuration de lancement
1. Cliquez sur la flèche à côté du bouton Run (▶️)
2. Sélectionnez **Edit Configurations...**
3. Vérifiez que :
   - **Launch:** est défini sur **Default Activity**
   - **Module:** est défini sur **app**
4. Cliquez sur **OK**
5. Relancez l'application

### Solution 5 : Vérifier le manifest
Assurez-vous que dans `AndroidManifest.xml`, l'activité principale a :
```xml
<activity
    android:name="com.youtubesummary.app.MainActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

### Solution 6 : Vérifier le package name
Assurez-vous que le package dans `MainActivity.kt` correspond :
```kotlin
package com.youtubesummary.app
```

Et que dans `build.gradle.kts` :
```kotlin
namespace = "com.youtubesummary.app"
```

## Autres erreurs courantes

### Erreur "Gradle sync failed"
- Vérifiez votre connexion Internet
- Allez dans **File > Settings > Build, Execution, Deployment > Gradle**
- Vérifiez que **Gradle JDK** est configuré (JDK 17 recommandé)

### Erreur "SDK not found"
- Allez dans **Tools > SDK Manager**
- Installez **Android SDK Platform 34**
- Installez **Android SDK Build-Tools**

### L'application se lance mais plante
- Vérifiez les logs dans **Logcat** (en bas de l'écran)
- Cherchez les erreurs en rouge
- Vérifiez que toutes les permissions sont accordées

## Si rien ne fonctionne

1. Fermez Android Studio complètement
2. Supprimez les dossiers suivants dans le projet :
   - `.gradle`
   - `.idea`
   - `app/build`
   - `build`
3. Rouvrez Android Studio
4. Ouvrez le projet
5. Laissez Android Studio synchroniser
6. Essayez de relancer

