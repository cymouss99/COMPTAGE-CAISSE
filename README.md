# Comptage caisse

Application Android de comptage d'espèces pour téléphone Redmi.

## Fonctionnalités
- Onglets BILLETS et PIÈCES.
- Saisie avec pavé numérique intégré.
- Bouton vert pour valider la quantité et passer à la coupure suivante.
- Bouton rouge pour effacer uniquement la saisie en cours.
- Sélection d'une autre coupure : la saisie en cours est validée automatiquement.
- Effacement général avec confirmation.
- Totaux billets, pièces et somme générale calculés en centimes.

## Télécharger l'APK
Chaque push sur `main` déclenche une compilation GitHub Actions. Ouvrir l'onglet **Actions**, sélectionner **Android APK**, puis télécharger l'artefact **Comptage-Caisse-APK** du dernier lancement réussi.

## Compilation locale
Nécessite Java 17, Android SDK 35 et Gradle 8.9 :

```bash
gradle assembleDebug
```
