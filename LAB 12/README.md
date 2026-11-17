# Лабораторная №12 — вариант 17 «Рестораны» (JavaFX + SQLite)

## Запуск
- IntelliJ IDEA: открыть папку как Maven-проект, JDK 17+, запустить класс `kz.atu.lab12.Launcher`
- или в терминале: `mvn javafx:run`

Файл БД `restaurants.db` создаётся рядом с проектом при первом запуске (схема + демо-данные).

## Аккаунты
| Роль | Логин | Пароль |
|---|---|---|
| Пользователь | user | user123 |
| Администратор | admin | admin123 |

Пароли в БД хранятся как PBKDF2-HMAC-SHA256 + соль (не в открытом виде).

## Права
- Пользователь: пишет и изменяет свой отзыв (1 отзыв на заведение, оценка 1–10; 10 = 5 звёзд, звезда = 2, половина = 1).
- Администратор: подтверждает/отклоняет отзывы (вкладка «Модерация»), удаляет отзывы; CRUD заведений (для требований лабораторной).
- Рейтинг заведения = среднее по ПОДТВЕРЖДЁННЫМ отзывам. После правки отзыв снова уходит на проверку.

## Структура
```
src/main/java/kz/atu/lab12/
  Launcher, RestaurantApplication
  model/       Restaurant, Review, User, Role, ReviewStatus, Category
  repository/  Database, UserRepository, RestaurantRepository, ReviewRepository
  controller/  LoginController, MainController
  util/        MapPane (карта), StarsView (звёзды), PasswordUtil
src/main/resources/kz/atu/lab12/  login-view.fxml, main-view.fxml
```

## Типы заведений (значки на карте)
🍔 фастфуд · 🥐 выпечка · 🍱 суши · 🥡 китайская · 🍕 пиццерия · 🍿 кинотеатр · 🍜 раменная · 🍩 кондитерская · 🍽️ ресторан · ☕ кофейня · 🍖 национальная кухня · 🍺 паб/бар
