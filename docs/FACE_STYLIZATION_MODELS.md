# Modèles de stylisation faciale

Trois modèles Google MediaPipe Face Stylizer sont configurés dans le build Android :

- `face_stylizer_color_sketch.task` — croquis couleur
- `face_stylizer_color_ink.task` — encre couleur
- `face_stylizer_oil_painting.task` — peinture à l'huile

Les fichiers sont récupérés depuis les URL officielles Google Storage par la tâche Gradle `downloadFaceStylizerModels`, puis placés dans `app/src/main/assets`. Le build vérifie une taille minimale et journalise le SHA-256 obtenu. Le hash n'est pas encore épinglé : le build ne doit donc pas être présenté comme une vérification cryptographique de provenance.

Le runtime `FaceStylizationEngine` appelle l'API Android MediaPipe FaceStylizer en mode IMAGE. L'onglet Visages permet de sélectionner une photo, un modèle, puis d'exécuter la stylisation et d'afficher le bitmap retourné.

Limites : ces modèles sont de la stylisation artistique du visage, pas du face swap ou du remplacement photoréaliste d'identité. La classe fonctionne actuellement en mode IMAGE; le pipeline temps réel CameraX et le traitement image-par-image Media3 ne sont pas encore connectés à ce moteur. Aucun modèle de remplacement d'identité n'est embarqué, car les poids populaires examinés ont des restrictions Non-Commercial, ResearchRAIL ou OpenRAIL-AS. Une licence commerciale explicite est nécessaire avant leur distribution.

Les modèles Face Stylizer sont documentés par Google AI Edge. Les modèles peuvent aussi être entraînés/personnalisés avec MediaPipe Model Maker. Sources : https://developers.google.com/edge/api/mediapipe/java/com/google/mediapipe/tasks/vision/facestylizer/FaceStylizer et https://developers.google.com/edge/api/mediapipe/python/mediapipe_model_maker/face_stylizer/FaceStylizer.
