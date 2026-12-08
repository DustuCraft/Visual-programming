# Планировщик путешествий

Лабораторная работа №15, вариант 17 — «Планировщик путешествий» (CRUD + фильтр + сохранение + пакет).

Настольное приложение на **Java 21 + JavaFX + FXML**. Пользователь создаёт **путёвку** (направление, даты,
отель, число туристов, статус) и составляет **план поездки**: достопримечательности, экскурсии, транспорт,
питание, развлечения. Для каждого направления выбирается **фоновая фотография** — главное окно и окно плана
показывают её на заднем плане, а при выборе другой путёвки фон плавно меняется.

![Главное окно](screenshots/01-main.png)

## Возможности

| Область | Что реализовано |
|---|---|
| Экраны | Главное окно · план поездки · форма путёвки · форма пункта плана (4 FXML) |
| CRUD | Добавление / изменение / удаление путёвок и пунктов плана |
| Фильтр | Поиск по названию, городу, стране, отелю + фильтр по статусу; фильтр плана по типу пункта |
| Расчёты | Ночей, стоимость отеля, стоимость плана, итого и на человека |
| Валидация | Пустые поля, даты, формат времени ЧЧ:ММ, числа, диапазон дат пункта внутри поездки |
| Сохранение | JSON (UTF-8) в `~/.travel-planner/trips.json`, запись через временный файл |
| Надёжность | Повреждённый JSON → резервная копия `.bak`, приложение не падает; глобальный обработчик ошибок |
| Демо-данные | 6 путёвок при первом запуске (Шотландия, Будапешт, Чинкве-Терре, Норвегия, Рио, Комодо) |

## Архитектура

```
src/main/java/kz/atu/app/
  MainApp.java, Launcher.java
  model/        Trip, PlanItem, TripStatus, PlanItemType        — данные и расчёты
  service/      TripService, DemoData                           — логика, валидация, поиск
  repository/   TripRepository, JsonTripRepository              — хранение в JSON
  controller/   Main / Plan / TripForm / PlanItemForm           — только работа с интерфейсом
  util/         Alerts, Backgrounds, Format, Views, AppPaths
src/main/resources/kz/atu/app/
  *.fxml  style.css  images/ (фоны направлений)
```

* **Model** не знает про JavaFX, **Service** не знает про интерфейс — поэтому они покрываются unit-тестами.
* **Controller** вызывает Service, показывает результат и ошибки.
* Все ресурсы грузятся через `getResource()` — работает из JAR и runtime image.
* Пользовательские данные лежат вне resources (в домашнем каталоге).

## Требования

* JDK 21+ (с `jlink` и `jpackage`)
* Apache Maven 3.9+
* Интернет при первой сборке (зависимости: JavaFX 21, Gson 2.10.1, JUnit 5)

## Сборка и запуск

```bash
mvn clean test          # 14 unit-тестов
mvn clean package       # JAR + все библиотеки в target/dist
mvn javafx:run          # запуск из Maven (модульный режим)
```

### Runtime image (jlink)

```bash
mvn clean javafx:jlink
# Linux/macOS: target/travel-planner-runtime/bin/TravelPlanner
# Windows:     target\travel-planner-runtime\bin\TravelPlanner.bat
```

### Пакет распространения (jpackage)

```bash
scripts/build-release.sh        # Linux/macOS
scripts\build-release.bat       # Windows
```

Получится `release/TravelPlanner` (app-image) — его можно запускать без IDE и без установленной Java.
Установщик (`exe/msi`, `dmg/pkg`, `deb/rpm`) собирается на целевой ОС заменой `--type app-image`
на нужный тип (для `exe/msi` на Windows нужен WiX Toolset).

## Где хранятся данные

`~/.travel-planner/trips.json` (Windows: `C:\Users\<имя>\.travel-planner\trips.json`).
Чтобы вернуть демо-данные — закройте приложение и удалите этот файл.

## Как добавить свой фон

1. Положите картинку в `src/main/resources/kz/atu/app/images/` (лучше от 1200 px по ширине).
2. Добавьте строку в список `ALL` в `util/Backgrounds.java`:
   `new Background("paris", "Франция — Париж", "paris.jpg")`.
3. Фон появится в форме путёвки в списке «Фон направления».

## Структура репозитория

`pom.xml` · `src/` · `docs/` (чек-лист, тест-кейсы) · `screenshots/` · `scripts/` · `README.md`
