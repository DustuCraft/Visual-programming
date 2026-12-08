@echo off
rem Сборка релиза 1.0 (Windows). Запускать из корня проекта. Нужны JDK 21+ и Maven.
call mvn clean test package || exit /b 1

if exist release rmdir /s /q release
mkdir release
copy /y target\travel-planner-1.0.0.jar target\dist\ >nul

jpackage --type app-image ^
  --name TravelPlanner ^
  --app-version 1.0.0 ^
  --input target\dist ^
  --main-jar travel-planner-1.0.0.jar ^
  --main-class kz.atu.app.Launcher ^
  --dest release || exit /b 1

echo Готово: release\TravelPlanner\TravelPlanner.exe
