package kz.atu.app.util;

import java.nio.file.Path;

/** Пути к пользовательским данным. Данные хранятся вне JAR и вне каталога resources. */
public final class AppPaths {
    private AppPaths() {
    }

    public static Path dataDir() {
        return Path.of(System.getProperty("user.home"), ".travel-planner");
    }

    public static Path dataFile() {
        return dataDir().resolve("trips.json");
    }
}
