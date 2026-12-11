@echo off
rem Builds dist\PasswordStrengthChecker\PasswordStrengthChecker.exe
rem Needs a JDK (17 or newer). Double-click this file to run it.
setlocal
cd /d "%~dp0"

set "JDK_BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jpackage.exe" set "JDK_BIN=%JAVA_HOME%\bin\"
if not defined JDK_BIN for /d %%D in ("%ProgramFiles%\Java\jdk*") do if exist "%%D\bin\jpackage.exe" set "JDK_BIN=%%D\bin\"
if not defined JDK_BIN (
    where jpackage >nul 2>nul || (
        echo ERROR: JDK not found. Install a JDK and set JAVA_HOME.
        goto :fail
    )
)

echo [1/4] Cleaning old build...
if exist dist rmdir /s /q dist
if exist dist (
    echo ERROR: could not delete the dist folder. Close the app and try again.
    goto :fail
)

echo [2/4] Compiling...
"%JDK_BIN%javac" -d dist\classes src\*.java || goto :fail

echo [3/4] Creating jar...
mkdir dist\input
"%JDK_BIN%jar" --create --file dist\input\app.jar --main-class PasswordCheckerApp -C dist\classes . || goto :fail

echo [4/4] Creating exe, this takes about a minute...
"%JDK_BIN%jpackage" --type app-image --name PasswordStrengthChecker --input dist\input --main-jar app.jar --icon assets\icon.ico --add-modules java.desktop --dest dist || goto :fail

echo.
echo Done: %cd%\dist\PasswordStrengthChecker\PasswordStrengthChecker.exe
pause
exit /b 0

:fail
echo.
echo Build failed.
pause
exit /b 1
