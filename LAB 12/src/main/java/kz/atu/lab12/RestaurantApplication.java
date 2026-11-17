package kz.atu.lab12;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import kz.atu.lab12.controller.MainController;
import kz.atu.lab12.model.User;
import kz.atu.lab12.repository.Database;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RestaurantApplication extends Application {
    private static final Logger LOG = Logger.getLogger(RestaurantApplication.class.getName());
    private static Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Рестораны и кафе Алматы");
        try {
            Database.init();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Не удалось инициализировать БД", e);
            Alert alert = new Alert(Alert.AlertType.ERROR, "Не удалось открыть базу данных. Проверьте права на файл restaurants.db.");
            alert.setHeaderText(null);
            alert.showAndWait();
            Platform.exit();
            return;
        }
        showLogin();
        stage.show();
    }

    public static void showLogin() {
        try {
            swap("login-view.fxml", 480, 460);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить login-view.fxml", e);
        }
    }

    public static void showMain(User user) {
        try {
            MainController controller = swap("main-view.fxml", 1200, 780);
            controller.setUser(user);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить main-view.fxml", e);
        }
    }

    private static <T> T swap(String fxml, double w, double h) throws IOException {
        FXMLLoader loader = new FXMLLoader(RestaurantApplication.class.getResource(fxml));
        Parent root = loader.load();
        stage.setScene(new Scene(root, w, h));
        stage.centerOnScreen();
        return loader.getController();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
