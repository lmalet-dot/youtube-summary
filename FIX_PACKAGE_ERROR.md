# Résolution de l'erreur "Failed to clean up output files"

Cette erreur est souvent causée par OneDrive qui verrouille les fichiers de build.

## Solution 1 : Nettoyer le projet (Recommandé)

Dans Android Studio :

1. **Build > Clean Project**
2. Attendez que le nettoyage se termine
3. **Build > Rebuild Project**

## Solution 2 : Désactiver temporairement OneDrive

1. Clic droit sur l'icône OneDrive dans la barre des tâches
2. **Paramètres > Compte > Choisir les dossiers**
3. Désactivez la synchronisation pour le dossier `C:\Users\conta\OneDrive\Documents\Laurent\Crypto`
4. Ou déplacez le projet hors de OneDrive vers un dossier local (ex: `C:\AndroidProjects\youtube-summary-app`)

## Solution 3 : Fermer les processus qui utilisent les fichiers

1. Fermez complètement Android Studio
2. Vérifiez dans le Gestionnaire des tâches qu'aucun processus Java/Gradle ne tourne
3. Attendez 10-15 secondes
4. Rouvrez Android Studio
5. **Build > Clean Project**
6. **Build > Rebuild Project**

## Solution 4 : Supprimer manuellement les fichiers de build

1. Fermez Android Studio complètement
2. Supprimez ces dossiers :
   - `app/build`
   - `build` (à la racine)
3. Rouvrez Android Studio
4. **Build > Rebuild Project**

## Solution 5 : Déplacer le projet hors de OneDrive (Solution permanente)

C'est la meilleure solution pour éviter les problèmes futurs :

1. Créez un dossier local : `C:\AndroidProjects\`
2. Copiez le projet : `C:\Users\conta\OneDrive\Documents\Laurent\Crypto\youtube-summary-app` vers `C:\AndroidProjects\youtube-summary-app`
3. Ouvrez le projet depuis le nouveau dossier dans Android Studio
4. Testez que tout fonctionne

## Solution 6 : Configurer OneDrive pour exclure les dossiers de build

1. Clic droit sur l'icône OneDrive
2. **Paramètres > Sauvegarde > Gérer la sauvegarde**
3. Ajoutez des exclusions pour :
   - `**/build/`
   - `**/.gradle/`
   - `**/app/build/`

