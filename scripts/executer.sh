#!/usr/bin/env bash
set -euo pipefail
echo "Compilation et tests"
mvn -B -ntp clean verify
echo "Partie I - Lecture des acteurs"
mvn -q -pl TestJpa exec:java -Dexec.args=--verifier
echo "Partie II - Generation du schema"
java -jar GestionBoutiques/target/GestionBoutiques-1.0.0.jar
