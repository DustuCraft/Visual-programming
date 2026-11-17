package kz.atu.lab12.util;

import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import kz.atu.lab12.model.Restaurant;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Схематичная карта центра Алматы (без интернета): координаты (широта/долгота)
 * проецируются на Pane; маркеры — эмодзи типа заведения. Горы (Заилийский Алатау) — на юге (внизу).
 */
public class MapPane extends Pane {
    public static final double LAT_MIN = 43.180, LAT_MAX = 43.265;
    public static final double LON_MIN = 76.880, LON_MAX = 76.975;

    // название, широта1, долгота1, широта2, долгота2 (схематично)
    private static final Object[][] ROADS = {
            {"пр. Аль-Фараби", 43.2165, 76.880, 43.2195, 76.975},
            {"пр. Абая", 43.2410, 76.880, 43.2400, 76.975},
            {"ул. Райымбека", 43.2600, 76.880, 43.2620, 76.975},
            {"пр. Достык", 43.180, 76.9625, 43.265, 76.9560},
            {"пр. Назарбаева", 43.180, 76.9470, 43.265, 76.9470},
            {"ул. Сейфуллина", 43.180, 76.9350, 43.265, 76.9350},
    };

    private final Consumer<Restaurant> onSelect;
    private List<Restaurant> restaurants = List.of();

    public MapPane(Consumer<Restaurant> onSelect) {
        this.onSelect = onSelect;
        setMinSize(600, 400);
        setPrefSize(900, 560);
        setStyle("-fx-background-color: #eaf1e4;");
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
        widthProperty().addListener(o -> redraw());
        heightProperty().addListener(o -> redraw());
    }

    public void setRestaurants(List<Restaurant> list) {
        this.restaurants = List.copyOf(list);
        redraw();
    }

    private double x(double lon) { return (lon - LON_MIN) / (LON_MAX - LON_MIN) * getWidth(); }
    private double y(double lat) { return (LAT_MAX - lat) / (LAT_MAX - LAT_MIN) * getHeight(); }

    private void redraw() {
        if (getWidth() < 10 || getHeight() < 10) return;
        getChildren().clear();

        // горы
        double[][] ridge = {{76.880, 43.195}, {76.900, 43.188}, {76.920, 43.194}, {76.940, 43.186},
                {76.960, 43.192}, {76.975, 43.187}, {76.975, LAT_MIN}, {76.880, LAT_MIN}};
        Polygon mountains = new Polygon();
        for (double[] p : ridge) mountains.getPoints().addAll(x(p[0]), y(p[1]));
        mountains.setFill(Color.web("#c9d3c0"));
        mountains.setStroke(Color.web("#a9b79c"));
        Text mt = new Text(12, getHeight() - 10, "⛰ Заилийский Алатау (юг)");
        mt.setFill(Color.web("#6b7a5c"));
        getChildren().addAll(mountains, mt);

        // дороги
        for (Object[] r : ROADS) {
            double x1 = x((Double) r[2]), y1 = y((Double) r[1]);
            double x2 = x((Double) r[4]), y2 = y((Double) r[3]);
            Line line = new Line(x1, y1, x2, y2);
            line.setStroke(Color.WHITE);
            line.setStrokeWidth(6);
            Text label = new Text((String) r[0]);
            label.setFill(Color.web("#8a8a8a"));
            label.setStyle("-fx-font-size: 11px;");
            boolean vertical = Math.abs(x2 - x1) < Math.abs(y2 - y1);
            label.setX(vertical ? x2 + 6 : x1 + 8);
            label.setY(vertical ? 16 : y1 - 8);
            getChildren().addAll(line, label);
        }

        Text note = new Text(getWidth() - 235, 16, "Схематичная карта, не в масштабе");
        note.setFill(Color.web("#999999"));
        getChildren().add(note);

        // маркеры
        for (Restaurant r : restaurants) getChildren().add(marker(r));
    }

    private Node marker(Restaurant r) {
        Label emoji = new Label(r.category().emoji());
        emoji.setStyle("-fx-font-size: 20px;");
        StackPane bubble = new StackPane(emoji);
        bubble.setPrefSize(36, 36);
        bubble.setMinSize(36, 36);
        bubble.setMaxSize(36, 36);
        bubble.setStyle("-fx-background-color: white; -fx-background-radius: 18;"
                + "-fx-border-color: #c0392b; -fx-border-radius: 18; -fx-border-width: 2;");

        String score = r.reviewCount() == 0 ? "—" : String.format(Locale.US, "%.1f", r.avgRating());
        Label badge = new Label(score);
        badge.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-background-color: #fff3c4;"
                + "-fx-background-radius: 6; -fx-padding: 0 4 0 4;");

        VBox box = new VBox(1, bubble, badge);
        box.setAlignment(Pos.TOP_CENTER);
        box.setPrefWidth(48);
        box.setMinWidth(48);
        box.setMaxWidth(48);
        box.setLayoutX(x(r.lon()) - 24);
        box.setLayoutY(y(r.lat()) - 18);
        box.setCursor(Cursor.HAND);
        Tooltip.install(box, new Tooltip(r.name() + "\n" + r.category().title() + " • " + score + "/10"));
        box.setOnMouseEntered(e -> { box.setScaleX(1.2); box.setScaleY(1.2); box.toFront(); });
        box.setOnMouseExited(e -> { box.setScaleX(1); box.setScaleY(1); });
        box.setOnMouseClicked(e -> onSelect.accept(r));
        return box;
    }
}
