# Objets perdus et retrouvés sur le campus

Application Android en Java et XML pour déclarer et consulter des objets perdus ou trouvés.

## Fonctionnalités

- Créer, consulter, modifier et supprimer une annonce.
- Enregistrer une miniature prise avec l’application caméra disponible sur l’appareil.
- Consulter la photo depuis le détail de l’annonce.
- Partager le texte d’une annonce avec une autre application.
- Rechercher un lieu via l’API REST Nominatim d’OpenStreetMap et le sélectionner pour préremplir le formulaire.
- Conserver les annonces localement avec SQLite.

## Installation

Le fichier `app-debug.apk` à la racine est une version de démonstration. Il peut être installé sur un appareil Android compatible en autorisant l’installation depuis la source utilisée. Pour compiler, ouvrir le dossier du projet dans Android Studio et lancer `gradlew assembleDebug`. Android 7.0 (API 24) minimum.

## Démonstration pour la soutenance

1. Ouvrir l’application et choisir Voir les annonces.
2. Appuyer sur Ajouter, remplir les champs et prendre une photo si une caméra est disponible.
3. Publier, puis ouvrir l’annonce et choisir Voir pour afficher sa photo.
4. Modifier une annonce, puis tester le partage.
5. Rechercher un lieu avec Lieux et sélectionner un résultat.
6. Supprimer une annonce après confirmation.

## Architecture

Les activités gèrent les écrans et les interactions. Les fichiers XML décrivent les interfaces. `AnnonceDbHelper` gère SQLite et la migration de la base vers la version 2. La recherche HTTP s’exécute sur un thread séparé et les résultats sont affichés sur le thread principal.

## Limites

Les données sont propres à chaque appareil. La caméra externe renvoie une miniature, et sa disponibilité dépend de l’appareil. La recherche de lieux nécessite Internet et dépend du service public Nominatim. Une version de production multi-utilisateur nécessiterait un serveur et une authentification.

Données géographiques © OpenStreetMap contributors, via https://nominatim.openstreetmap.org/.
