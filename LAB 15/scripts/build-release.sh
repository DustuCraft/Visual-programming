#!/usr/bin/env bash
# Сборка релиза 1.0 (Linux/macOS). Запускать из корня проекта. Нужны JDK 21+ и Maven.
set -euo pipefail

mvn clean test package

# 1) app-image через jpackage (немодульный режим: JAR + библиотеки на classpath)
rm -rf release && mkdir -p release
cp target/travel-planner-1.0.0.jar target/dist/
jpackage --type app-image \
  --name TravelPlanner \
  --app-version 1.0.0 \
  --input target/dist \
  --main-jar travel-planner-1.0.0.jar \
  --main-class kz.atu.app.Launcher \
  --dest release

echo "Готово: release/TravelPlanner (запуск: release/TravelPlanner/bin/TravelPlanner)"
