@echo off
setlocal
pushd "%~dp0" || exit /b 1
chcp 65001 >nul
docker compose version >nul 2>&1 || goto local
docker info >nul 2>&1 || goto local
echo Preparation de MySQL avec Docker Desktop...
if not exist .env (
  powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop'; 'MYSQL_ROOT_PASSWORD','MYSQL_PASSWORD','LECTEUR_PASSWORD' | ForEach-Object { $_ + '=' + [guid]::NewGuid().ToString('N') } | Set-Content -Encoding Ascii .env"
  if errorlevel 1 goto erreur
)
docker compose up -d --wait --wait-timeout 210 mysql || goto erreur
docker compose run --rm --no-deps console || goto erreur
goto fin

:local
echo Mode local avec JDK 21 ou plus recent, Maven et MySQL Server 8.
where java.exe >nul 2>&1 || goto erreur
where mvn.cmd >nul 2>&1 || goto erreur
java scripts\MysqlLocal.java || goto erreur

:fin
echo Execution terminee.
popd
if not defined JPA_SANS_PAUSE pause
exit /b 0

:erreur
echo Verifiez Docker Desktop ou les outils locaux indiques dans README.md.
echo Le rapport et les resultats restent consultables dans le dossier docs.
popd
if not defined JPA_SANS_PAUSE pause
exit /b 1
