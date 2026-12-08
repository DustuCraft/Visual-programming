package kz.atu.app;

/**
 * Отдельный класс запуска без наследования от Application.
 * Нужен, чтобы JAR/jpackage в немодульном режиме запускались с JavaFX на classpath.
 */
public class Launcher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
