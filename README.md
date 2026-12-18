# [Lire le rapport du projet JEE / JPA (PDF)](docs/rapport.pdf)

**AlGASSIMOU BAH · DIC2 GIT**

École Polytechnique de Thiès · 2026–2027

[Schéma MySQL](docs/schema.pdf) · [Contrôles SQL](docs/preuves/controles.txt) · [Génération des entités](docs/preuves/generation-intellij.png) · [Liste des acteurs](docs/preuves/acteurs.txt)

## Exécution

[Télécharger le projet au format ZIP](https://github.com/algabah2004/ProjetJPAStandalone/archive/refs/heads/main.zip) et extraire le dossier.

- **Windows** — Double-cliquer sur `Demarrer.cmd`.
- **Linux ou macOS** — Dans le dossier extrait, exécuter `bash scripts/demarrer.sh`.

Le premier lancement nécessite Internet pour télécharger les dépendances. Avec **Docker Desktop** ou **Docker et Compose** en marche, le lanceur utilise MySQL, Java et Maven dans des conteneurs. La commande `docker compose stop` arrête la base après le test.

Sans Docker, le lanceur utilise **JDK 21 ou supérieur, Maven et MySQL Server 8**. Il crée une instance temporaire sur un port libre et la supprime à la fin. Sous Windows, les répertoires d’installation standard de MySQL 8.0 et 8.4 sont détectés. Pour un autre emplacement, définir `MYSQL_BIN` avec le chemin du dossier `bin` de MySQL.

## Résultats attendus

1. [TestJpa](TestJpa) lit les 16 entités et affiche les 200 acteurs de la sauvegarde.
2. [GestionBoutiques](GestionBoutiques) crée le [schéma `reseau_dvd`](docs/preuves/schema-hibernate.txt) et vérifie ses 14 tables et 15 clés étrangères. Le programme se termine après ce contrôle.

Le fichier fourni `01_schema.sql` supprime les schémas `client`, `boutique` et `stock` avant de les recréer. Utiliser le lanceur pour isoler la restauration des bases existantes.
