package kz.atu.app.util;

import kz.atu.app.MainApp;

import javafx.animation.FadeTransition;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Каталог фоновых изображений направлений и вспомогательные методы «cover»-отображения. */
public final class Backgrounds {

    /** Фон: ключ (хранится в JSON), подпись в списке и имя файла в resources/images. */
    public record Background(String key, String label, String file) {
        @Override
        public String toString() {
            return label;
        }
    }

    public static final List<Background> ALL = List.of(
            new Background("scotland", "Шотландия — замок Эйлен-Донан", "scotland.jpg"),
            new Background("budapest", "Венгрия — Будапешт", "budapest.jpg"),
            new Background("cinque-terre", "Италия — Чинкве-Терре", "cinque-terre.jpg"),
            new Background("norway", "Норвегия — северное сияние", "norway.jpg"),
            new Background("rio", "Бразилия — Рио-де-Жанейро", "rio.jpg"),
            new Background("komodo", "Индонезия — острова Комодо", "komodo.jpg"));

    private static final Map<String, Image> CACHE = new HashMap<>();

    private Backgrounds() {
    }

    public static Background find(String key) {
        for (Background b : ALL) {
            if (b.key().equals(key)) {
                return b;
            }
        }
        return ALL.get(0);
    }

    /** Загружает изображение через getResource() — работает и из JAR, и из runtime image. */
    public static Image image(String key) {
        Background b = find(key);
        return CACHE.computeIfAbsent(b.key(), k -> {
            var url = MainApp.class.getResource("images/" + b.file());
            return new Image(url.toExternalForm());
        });
    }

    /** Подписывает ImageView на размеры контейнера, чтобы картинка всегда «закрывала» всю область. */
    public static void install(ImageView view, Region host) {
        view.setPreserveRatio(false);
        host.widthProperty().addListener((o, a, b) -> fit(view, host.getWidth(), host.getHeight()));
        host.heightProperty().addListener((o, a, b) -> fit(view, host.getWidth(), host.getHeight()));
    }

    /** Показывает фон направления с плавным появлением. */
    public static void apply(ImageView view, Region host, String key) {
        Image img = image(key);
        if (view.getImage() == img) {
            return;
        }
        view.setImage(img);
        fit(view, host.getWidth(), host.getHeight());
        FadeTransition fade = new FadeTransition(Duration.millis(450), view);
        fade.setFromValue(0.2);
        fade.setToValue(1.0);
        fade.play();
    }

    private static void fit(ImageView view, double w, double h) {
        Image img = view.getImage();
        if (img == null || w <= 0 || h <= 0) {
            return;
        }
        double scale = Math.max(w / img.getWidth(), h / img.getHeight());
        double vw = w / scale;
        double vh = h / scale;
        view.setViewport(new Rectangle2D((img.getWidth() - vw) / 2, (img.getHeight() - vh) / 2, vw, vh));
        view.setFitWidth(w);
        view.setFitHeight(h);
    }
}
