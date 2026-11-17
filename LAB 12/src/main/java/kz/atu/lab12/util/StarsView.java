package kz.atu.lab12.util;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

/**
 * Рейтинг из 5 звёзд по шкале 1..10: целая звезда = 2 балла, половина звезды = 1 балл.
 * Дробные значения (среднее) округляются до ближайшего балла.
 */
public class StarsView extends HBox {
    private final double size;

    public StarsView(double points, double size) {
        super(1);
        this.size = size;
        setAlignment(Pos.CENTER_LEFT);
        setRating(points);
    }

    public final void setRating(double points) {
        getChildren().clear();
        int p = (int) Math.round(Math.max(0, Math.min(10, points)));
        for (int i = 0; i < 5; i++) {
            int fill = Math.max(0, Math.min(2, p - 2 * i)); // 0 пусто, 1 половина, 2 полная
            getChildren().add(star(fill));
        }
    }

    private Node star(int fill) {
        Label back = new Label("★");
        back.setStyle("-fx-font-size: " + size + "px; -fx-text-fill: #d0d0d0;");
        StackPane pane = new StackPane(back);
        pane.setAlignment(Pos.CENTER_LEFT);
        if (fill > 0) {
            Label front = new Label("★");
            front.setStyle("-fx-font-size: " + size + "px; -fx-text-fill: #f5b301;");
            if (fill == 1) {
                front.layoutBoundsProperty().addListener((o, a, b) ->
                        front.setClip(new Rectangle(b.getWidth() / 2, b.getHeight())));
            }
            pane.getChildren().add(front);
        }
        return pane;
    }
}
