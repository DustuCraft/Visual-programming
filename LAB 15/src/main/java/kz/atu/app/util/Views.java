package kz.atu.app.util;

import kz.atu.app.MainApp;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

/** Открытие окон из FXML. Все ресурсы грузятся через getResource(), а не по путям файловой системы. */
public final class Views {
    private Views() {
    }

    public static String stylesheet() {
        return MainApp.class.getResource("style.css").toExternalForm();
    }

    /**
     * Загружает FXML, передаёт контроллер в init, показывает модальное окно и ждёт закрытия.
     * Возвращает контроллер, чтобы вызывающий код мог узнать результат.
     */
    public static <C> C showDialog(Window owner, String fxml, String title, boolean resizable, Consumer<C> init) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxml));
            Parent root = loader.load();
            C controller = loader.getController();
            init.accept(controller);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(stylesheet());

            Stage stage = new Stage();
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setTitle(title);
            stage.setResizable(resizable);
            stage.setScene(scene);
            if (resizable) {
                stage.setMinWidth(980);
                stage.setMinHeight(600);
            }
            stage.showAndWait();
            return controller;
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось загрузить " + fxml, e);
        }
    }
}
