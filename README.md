# [Lire le rapport JEE / JPA (PDF)](docs/rapport.pdf)

**Gestion d’un réseau de vidéoclubs** · AlGASSIMOU BAH · DIC2 GIT

[Schéma MySQL (PNG)](docs/schema.png) · [Contrôles SQL](docs/preuves/controles.txt) · [Liste des acteurs](docs/preuves/acteurs.txt)

## I. Restaurer la base avec MySQL et JPA

Les [scripts SQL](sql) restaurent les schémas `client`, `boutique` et `stock`, puis ajoutent un film. La vue `film_list` le lit directement. Un déclencheur le copie dans `film_text`.

Dans [TestJpa](TestJpa), `ListActeur` vérifie les [16 entités générées avec IntelliJ](docs/preuves/generation-intellij.png) et affiche les **200 acteurs** par identifiant.

## II. Gérer plusieurs boutiques

Dans [GestionBoutiques](GestionBoutiques), une offre associe un film à une boutique qui fixe ses propres tarifs. Au démarrage de Spring Boot, Hibernate [génère le schéma](docs/preuves/schema-hibernate.txt) à partir des entités JPA. Le programme vérifie les **14 tables et 15 clés étrangères**, puis se termine.

## Exécution

[Télécharger et extraire le ZIP](https://github.com/algabah2004/ProjetJPAStandalone/archive/refs/heads/main.zip). Le premier lancement nécessite Internet.

- **Windows** — Double-cliquer sur `Demarrer.cmd`.
- **Linux ou macOS** — Exécuter `bash scripts/demarrer.sh` à la racine du projet.

Avec **Docker Desktop** ou **Docker Compose**, le lanceur utilise des conteneurs. Pour arrêter MySQL, exécuter `docker compose stop`.

Sans Docker, prévoir **JDK 21 ou supérieur, Maven et MySQL Server 8**. Si nécessaire, définir `MYSQL_BIN` avec le chemin du dossier `bin` de MySQL.

Le lanceur isole la restauration pour protéger les bases existantes. Le script `01_schema.sql` supprime les trois schémas avant de les recréer.
