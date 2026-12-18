#!/usr/bin/env bash
set -eu
MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot <<SQL
CREATE USER 'lecteur'@'%' IDENTIFIED BY '$LECTEUR_PASSWORD';
GRANT SELECT, SHOW VIEW ON stock.* TO 'lecteur'@'%';
GRANT SELECT, SHOW VIEW ON client.* TO 'lecteur'@'%';
GRANT SELECT, SHOW VIEW ON boutique.* TO 'lecteur'@'%';
SQL
