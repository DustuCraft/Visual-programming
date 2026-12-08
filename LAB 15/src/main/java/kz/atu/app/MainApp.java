package kz.atu.app;

import kz.atu.app.controller.MainController;
import kz.atu.app.repository.JsonTripRepository;
import kz.atu.app.service.TripService;
import kz.atu.app.util.Alerts;
import kz.atu.app.util.AppPaths;
import kz.atu.app.util.Views;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Любая непойманная ошибка показывается пользователю, а приложение не закрывается
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            Platform.runLater(() -> Alerts.error(null, "Непредвиденная ошибка", String.valueOf(error.getMessage())));
        });

        TripService service;
        try {
            service = new TripService(new JsonTripRepository(AppPaths.dataFile()));
            service.seedDemoIfFirstRun();
        } catch (RuntimeException e) {
            Alerts.error(null, "Не удалось открыть данные", e.getMessage());
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("main-view.fxml"));
        Parent root = loader.load();
        MainController controller = loader.getController();
        controller.init(service);

        Scene scene = new Scene(root, 1240, 740);
        scene.getStylesheets().add(Views.stylesheet());

        stage.setTitle("Планировщик путешествий");
        stage.setMinWidth(1080);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
