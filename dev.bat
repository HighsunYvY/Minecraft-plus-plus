@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
    set "GAME_JDK=%LOCALAPPDATA%\Packages\Microsoft.4297127D64EC6_8wekyb3d8bbwe\LocalCache\Local\runtime\java-runtime-epsilon\windows-x64\java-runtime-epsilon"
)
if not defined JAVA_HOME if exist "%GAME_JDK%\bin\javac.exe" set "JAVA_HOME=%GAME_JDK%"
if "%~1"=="" (
    call gradlew.bat releaseJar
) else (
    call gradlew.bat %*
)
exit /b %ERRORLEVEL%
