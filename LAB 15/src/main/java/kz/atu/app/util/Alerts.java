package kz.atu.app.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.util.List;

/** Стандартные диалоги. */
public final class Alerts {
    private Alerts() {
    }

    public static void info(Window owner, String header, String message) {
        show(Alert.AlertType.INFORMATION, owner, "Информация", header, message);
    }

    public static void error(Window owner, String header, String message) {
        show(Alert.AlertType.ERROR, owner, "Ошибка", header, message);
    }

    public static void validation(Window owner, List<String> errors) {
        StringBuilder sb = new StringBuilder();
        for (String e : errors) {
            sb.append("• ").append(e).append('\n');
        }
        show(Alert.AlertType.WARNING, owner, "Проверка данных", "Исправьте ошибки в форме", sb.toString().trim());
    }

    public static boolean confirm(Window owner, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Подтверждение");
        alert.setHeaderText(header);
        if (owner != null) {
            alert.initOwner(owner);
        }
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    private static void show(Alert.AlertType type, Window owner, String title, String header, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.showAndWait();
    }
}
