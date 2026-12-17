@echo off
rem ============================================================================
rem  Lancement local de formInetum sur des bases H2 (sans Oracle)
rem ----------------------------------------------------------------------------
rem  A executer apres build.bat.
rem  Double-clic : un menu propose l'API REST ou un batch.
rem  En ligne de commande :
rem          run.bat api                    demarre l'API REST
rem          run.bat batch nomDuJob         lance un job Spring Batch puis s'arrete
rem
rem  L'API et le batch partagent les memes bases H2, stockees dans target\h2 :
rem  les donnees sont conservees d'un lancement a l'autre et remises a zero par
rem  build.bat. H2 et sa configuration restent dans src\test : ils ne sont
rem  jamais embarques dans les jars livres.
rem  La fenetre attend une touche a la fin ; NO_PAUSE=1 pour un lancement
rem  automatique.
rem ============================================================================

rem ---------------------------- Configuration ---------------------------------
set "JAVA_HOME=C:\Workspaces\Tools\jdk-25.0.1"
set "MAVEN_HOME=C:\Workspaces\Tools\apache-maven-3.9.11"
rem ----------------------------------------------------------------------------

setlocal
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
set "CODE=0"

cd /d "%~dp0"

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERREUR] JDK introuvable : %JAVA_HOME%
    goto erreur
)
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo [ERREUR] Maven introuvable : %MAVEN_HOME%
    goto erreur
)
if not exist "form-infra-jpa\target\form-infra-jpa-*-tests.jar" (
    echo [ERREUR] Projet non compile : lancez d'abord build.bat
    goto erreur
)

rem ------------------------------ Choix de la cible ---------------------------
set "CIBLE=%~1"
set "JOB=%~2"
if defined CIBLE goto cibleChoisie
echo Que voulez-vous lancer, sur les bases H2 locales ?
echo   1 - API REST
echo   2 - Batch
set "CHOIX="
set /p "CHOIX=Votre choix, 1 ou 2 : "
if defined CHOIX set "CHOIX=%CHOIX: =%"
if "%CHOIX%"=="1" set "CIBLE=api"
if "%CHOIX%"=="2" set "CIBLE=batch"

:cibleChoisie
if /i "%CIBLE%"=="api" goto api
if /i "%CIBLE%"=="batch" goto batch
echo [ERREUR] Choix invalide.
echo Usage : run.bat api ^| run.bat batch ^<nomDuJob^>
goto erreur

rem ------------------------------ Lancement -----------------------------------
:api
echo.
echo Demarrage de l'API sur H2
echo   API     : http://localhost:8080/swagger-ui.html
echo   Console : http://localhost:8080/h2-console  - utilisateur sa, mot de passe vide
echo   Arret   : Ctrl+C
echo.
call mvn -B -pl form-exposition spring-boot:test-run
set "CODE=%ERRORLEVEL%"
goto fin

:batch
if not defined JOB set /p "JOB=Nom du job a lancer : "
if not defined JOB (
    echo [ERREUR] Nom du job obligatoire.
    goto erreur
)
echo.
echo Lancement du job %JOB% sur H2
echo.
call mvn -B -pl form-batch spring-boot:test-run "-Dspring-boot.run.arguments=--spring.batch.job.name=%JOB%"
set "CODE=%ERRORLEVEL%"
goto fin

:erreur
set "CODE=1"

:fin
echo.
echo Code retour : %CODE%
if not defined NO_PAUSE pause
endlocal & exit /b %CODE%
