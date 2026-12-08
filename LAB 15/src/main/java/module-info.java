module kz.atu.app {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    // FXMLLoader создаёт контроллеры через рефлексию
    opens kz.atu.app.controller to javafx.fxml;
    // Gson читает/пишет поля моделей через рефлексию
    opens kz.atu.app.model to com.google.gson, javafx.base;

    exports kz.atu.app;
    exports kz.atu.app.model;
    exports kz.atu.app.service;
    exports kz.atu.app.repository;
}
