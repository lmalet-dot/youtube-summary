# Résolution de l'erreur "Cannot snapshot ... not a regular file"

Cette erreur est causée par un problème de cache Gradle. Voici les solutions :

## Solution 1 : Nettoyer le projet (Recommandé)

Dans Android Studio :

1. **Build > Clean Project**
2. Attendez que le nettoyage se termine
3. **Build > Rebuild Project**
4. Relancez l'application

## Solution 2 : Invalider les caches

1. **File > Invalidate Caches / Restart**
2. Cochez toutes les options :
   - Clear file system cache and Local History
   - Clear downloaded shared indexes
   - Clear VCS Log caches and indexes
3. Cliquez sur **Invalidate and Restart**
4. Attendez qu'Android Studio redémarre
5. **Build > Rebuild Project**

## Solution 3 : Nettoyer manuellement (Si les solutions précédentes ne fonctionnent pas)

### Dans Android Studio :

1. Fermez Android Studio complètement
2. Supprimez manuellement les dossiers suivants dans le projet :
   - `.gradle` (à la racine du projet)
   - `app/build` (dossier build de l'app)
   - `build` (dossier build à la racine)
   - `.idea` (optionnel, sera recréé)

### Via le terminal (PowerShell) :

```powershell
# Naviguer vers le dossier du projet
cd "C:\Users\conta\OneDrive\Documents\Laurent\Crypto\youtube-summary-app"

# Supprimer les dossiers de build
Remove-Item -Recurse -Force .gradle -ErrorAction SilentlyContinue
Remove-Item -Recurse -Force app\build -ErrorAction SilentlyContinue
Remove-Item -Recurse -Force build -ErrorAction SilentlyContinue
```

3. Rouvrez Android Studio
4. Ouvrez le projet
5. Laissez Gradle synchroniser
6. **Build > Rebuild Project**

## Solution 4 : Nettoyer le cache Gradle global

Si rien ne fonctionne, nettoyez le cache Gradle global :

### Windows :

1. Fermez Android Studio
2. Ouvrez l'Explorateur de fichiers
3. Naviguez vers : `C:\Users\conta\.gradle\caches`
4. Supprimez le contenu de ce dossier (ou le dossier entier)
5. Rouvrez Android Studio
6. Ouvrez le projet
7. Gradle va re-télécharger les dépendances

## Solution 5 : Vérifier les permissions

Parfois, le problème vient des permissions de fichiers (surtout avec OneDrive) :

1. Vérifiez que vous avez les droits d'écriture sur le dossier du projet
2. Si le projet est dans OneDrive, assurez-vous que les fichiers ne sont pas en "Fichiers à la demande"
3. Désactivez temporairement la synchronisation OneDrive pour le dossier du projet

## Après avoir nettoyé

1. **File > Sync Project with Gradle Files**
2. Attendez la synchronisation
3. **Build > Rebuild Project**
4. Relancez l'application

## Si le problème persiste

Vérifiez que :
- Vous avez assez d'espace disque
- Aucun autre processus n'utilise les fichiers
- Les permissions sont correctes
- Java/JDK est correctement configuré dans Android Studio

