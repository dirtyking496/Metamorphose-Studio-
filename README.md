# Métamorphose Studio

Application Android native indépendante de SSPACE.

## Architecture retenue
- Kotlin + Jetpack Compose pour l'interface Android.
- CameraX pour la caméra et la capture vidéo.
- ML Kit Face Detection pour la détection faciale locale.
- ONNX Runtime à intégrer après validation des modèles et de leurs licences.
- AndroidX Media3 Transformer pour le pipeline de montage et d'export.

## État réel du projet
Cette première base comprend l'interface Android, la navigation, la caméra, la détection faciale, l'enregistrement vidéo et les sélecteurs d'importation. Elle ne constitue pas encore l'application finale.

## Fonctions restant à intégrer et tester
- Rendu de transformation faciale en direct (masques/visages IA).
- Conversion vocale IA opérationnelle avec modèles importables autorisés.
- Synchronisation labiale.
- Montage vidéo complet et export MP4 4K sur appareils compatibles.
- Tests sur appareils Android physiques, performances, permissions et stabilité.

## Compilation automatisée
Le workflow GitHub Actions construit l'APK debug à chaque push sur `main` et le publie comme artefact de compilation. Un build réussi ne remplace pas les tests sur téléphone.

## Environnement
Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, compileSdk 35 et minSdk 26.
