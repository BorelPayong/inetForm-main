@echo off
rem ============================================================================
rem  Compilation de formInetum
rem ----------------------------------------------------------------------------
rem  Usage : build.bat            compile, lance tous les tests et controle la
rem                               couverture (80 %% minimum)
rem          build.bat rapide     compile sans lancer les tests
rem
rem  La fenetre attend une touche a la fin. Pour un lancement automatique
rem  (CI, autre script), definir NO_PAUSE=1.
rem ============================================================================

rem ---------------------------- Configuration ---------------------------------
set "JAVA_HOME=C:\Workspaces\Tools\jdk-25.0.1"
set "MAVEN_HOME=C:\Workspaces\Tools\apache-maven-3.9.11"
rem ----------------------------------------------------------------------------

setlocal
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
set "CODE=0"

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERREUR] JDK introuvable : %JAVA_HOME%
    goto erreur
)
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo [ERREUR] Maven introuvable : %MAVEN_HOME%
    goto erreur
)

rem Le script fonctionne quel que soit le dossier depuis lequel il est lance
cd /d "%~dp0"

if /i "%~1"=="rapide" (
    echo Compilation sans tests...
    call mvn -B clean install -DskipTests
) else (
    echo Compilation avec tests et controle de couverture...
    call mvn -B clean install
)
set "CODE=%ERRORLEVEL%"

echo.
if "%CODE%"=="0" (
    echo [OK] Build termine.
    echo      Rapport de couverture : jacoco-report\target\site\jacoco-aggregate\index.html
) else (
    echo [ERREUR] Build en echec, code %CODE%. Voir les messages [ERROR] ci-dessus.
)
goto fin

:erreur
set "CODE=1"

:fin
echo.
if not defined NO_PAUSE pause
endlocal & exit /b %CODE%
