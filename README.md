# Comptage caisse

Application Android de comptage d'espèces pour téléphone Redmi.

## Fonctionnalités
- Interface sombre, sans mode plein écran.
- Onglets BILLETS et PIÈCES.
- Toutes les pièces affichées simultanément, en grille de deux colonnes sans défilement.
- Saisie avec pavé numérique intégré (aucun clavier Android).
- Bouton vert pour valider la quantité et passer à la coupure suivante.
- Bouton rouge pour effacer uniquement la saisie en cours.
- Sélection d'une autre coupure : la saisie en cours est validée automatiquement.
- Bouton gris EFFACER TOUT avec confirmation, qui remet tout le comptage à zéro.
- Aucun total billets/pièces/général affiché.

## Télécharger l'APK
Chaque push sur `main` déclenche une compilation GitHub Actions. Ouvrir l'onglet **Actions**, sélectionner **Android APK**, puis télécharger l'artefact **Comptage-Caisse-APK** du dernier lancement réussi.

## Compilation locale
Nécessite Java 17, Android SDK 35 et Gradle 8.9 :

```bash
gradle assembleDebug
```
