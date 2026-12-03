@echo off
rem Builds the FYP Management System, runs the tests and packages a runnable JAR.
rem   build.bat           -> dist\FYP-Management-System-1.0.0.jar
rem   build.bat 1.2.0     -> dist\FYP-Management-System-1.2.0.jar
rem Needs a JDK 8 or newer (javac and jar on PATH).
setlocal EnableDelayedExpansion
cd /d "%~dp0"
set "ROOT=%CD%"
set "VERSION=%~1"
if "%VERSION%"=="" set "VERSION=1.0.0"
set "JAR=dist\FYP-Management-System-%VERSION%.jar"

set "RELEASE="
javac --release 8 -version >nul 2>&1 && set "RELEASE=--release 8"

echo ==^> Compiling
if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
mkdir build\classes
mkdir dist
rem Quoted, forward-slash paths keep javac happy when folder names contain spaces.
(for /r src %%f in (*.java) do (
    set "P=%%f"
    echo "!P:\=/!"
)) > build\sources.txt
javac %RELEASE% -nowarn -encoding UTF-8 -d build\classes @build\sources.txt || goto :fail

echo ==^> Running tests (in a scratch folder, so your data\ is never touched)
set "WORK=%TEMP%\fyp-tests-%RANDOM%"
mkdir "%WORK%"
set FAILED=0
for %%t in (AuthControllerTest DashboardControllerTest IdeaBankControllerTest DocumentControllerTest UseCaseTestSuite) do (
    pushd "%WORK%"
    java -Djava.awt.headless=true -cp "%ROOT%\build\classes" test.%%t > "%ROOT%\build\%%t.log" 2>&1
    set "RC=!ERRORLEVEL!"
    popd
    findstr /c:"FAIL:" "build\%%t.log" >nul && set "RC=1"
    findstr /r /c:"[1-9][0-9]* FAILED" "build\%%t.log" >nul && set "RC=1"
    if "!RC!"=="0" (echo     PASS  %%t) else (echo     FAIL  %%t - see build\%%t.log & set FAILED=1)
)
rmdir /s /q "%WORK%"
if "%FAILED%"=="1" goto :fail

echo ==^> Packaging %JAR%
rmdir /s /q build\classes\test
(
    echo Main-Class: Main
    echo Implementation-Title: FYP Management System
    echo Implementation-Version: %VERSION%
) > build\MANIFEST.MF
copy /y LICENSE build\classes\LICENSE >nul
jar cfm "%JAR%" build\MANIFEST.MF -C build\classes . || goto :fail

echo ==^> Done: %JAR%
echo     Run it with: java -jar %JAR%
exit /b 0

:fail
echo Build failed.
exit /b 1
