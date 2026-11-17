package kz.atu.lab12.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import kz.atu.lab12.RestaurantApplication;
import kz.atu.lab12.model.User;
import kz.atu.lab12.repository.UserRepository;

import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginController {
    private static final Logger LOG = Logger.getLogger(LoginController.class.getName());

    @FXML private TextField txtLogin;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final UserRepository users = new UserRepository();

    @FXML
    private void onLogin() {
        String login = txtLogin.getText().trim();
        String password = txtPassword.getText();
        if (login.isEmpty() || password.isEmpty()) {
            lblError.setText("Введите логин и пароль");
            return;
        }
        try {
            Optional<User> user = users.authenticate(login, password);
            if (user.isPresent()) {
                RestaurantApplication.showMain(user.get());
            } else {
                lblError.setText("Неверный логин или пароль");
                txtPassword.clear();
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Ошибка авторизации", e);
            lblError.setText("Ошибка подключения к базе данных");
        }
    }
}
