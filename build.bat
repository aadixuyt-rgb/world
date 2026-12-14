@echo off
setlocal
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle was not found. Install Gradle 8.12 and make sure gradle is on PATH.
  exit /b 1
)
gradle build
if errorlevel 1 exit /b %errorlevel%
echo Built mod: build\libs\WorldFX-1.0.0.jar
