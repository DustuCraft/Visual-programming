package kz.atu.app;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Универсальный лаунчер для запуска приложения "Планировщик путешествий".
 * <p>
 * Поддерживает два режима работы:
 * 1. Запуск из IDE / обычного JVM с загруженными в память библиотеками JavaFX.
 * 2. Прямой запуск файла (например, {@code java src/main/java/kz/atu/app/Launcher.java} из корня проекта
 *    или при отсутствии JavaFX в classpath): автоматически находит собранный runtime-образ
 *    либо запускает сборку и запуск через Maven ({@code mvn javafx:run}).
 */
public class Launcher {

    private static final String OS = System.getProperty("os.name", "").toLowerCase();
    private static final boolean IS_WINDOWS = OS.contains("win");

    public static void main(String[] args) {
        // Проверяем, доступен ли JavaFX в текущем classpath / module-path
        if (isJavaFxAvailable()) {
            try {
                MainApp.main(args);
                return;
            } catch (Throwable e) {
                System.err.println("[Launcher] Ошибка прямого запуска JavaFX: " + e.getMessage());
                System.err.println("[Launcher] Пробуем альтернативный способ запуска...");
            }
        }

        // Если запущено напрямую (например, java Launcher.java) без JavaFX в classpath —
        // ищем корень проекта и запускаем либо готовый runtime image, либо mvn javafx:run
        Path projectRoot = findProjectRoot();
        if (projectRoot == null) {
            System.err.println("Не удалось найти корень проекта (файл pom.xml) и модули JavaFX не подключены.");
            System.err.println("Запустите проект из IntelliJ IDEA или выполните в корне проекта: mvn javafx:run");
            System.exit(1);
        }

        System.out.println("[Launcher] Корень проекта: " + projectRoot.toAbsolutePath());

        // 1. Проверяем собранный релиз (jpackage)
        Path releaseBin = projectRoot.resolve(IS_WINDOWS
                ? "release/TravelPlanner/TravelPlanner.exe"
                : "release/TravelPlanner/bin/TravelPlanner");
        if (Files.isExecutable(releaseBin) || (IS_WINDOWS && Files.exists(releaseBin))) {
            System.out.println("[Launcher] Найден релизный образ, запускаем: " + releaseBin);
            runProcess(List.of(releaseBin.toAbsolutePath().toString()), projectRoot);
            return;
        }

        // 2. Проверяем собранный jlink runtime image
        Path jlinkBin = projectRoot.resolve(IS_WINDOWS
                ? "target/travel-planner-runtime/bin/TravelPlanner.bat"
                : "target/travel-planner-runtime/bin/TravelPlanner");
        if (Files.isExecutable(jlinkBin) || (IS_WINDOWS && Files.exists(jlinkBin))) {
            System.out.println("[Launcher] Найден runtime-образ jlink, запускаем: " + jlinkBin);
            runProcess(List.of(jlinkBin.toAbsolutePath().toString()), projectRoot);
            return;
        }

        // 3. Запускаем через Maven (mvn javafx:run)
        System.out.println("[Launcher] Готовый бинарный образ не найден. Запуск через Maven (javafx:run)...");
        String mvnCmd = resolveMavenCommand(projectRoot);
        List<String> command = new ArrayList<>();
        if (IS_WINDOWS) {
            command.add("cmd.exe");
            command.add("/c");
            command.add(mvnCmd);
        } else {
            command.add(mvnCmd);
        }
        command.add("javafx:run");

        int exitCode = runProcess(command, projectRoot);
        if (exitCode != 0) {
            System.err.println("[Launcher] Сборка/запуск через Maven завершились с кодом: " + exitCode);
            System.err.println("Убедитесь, что установлены JDK 21+ и Apache Maven, а также есть доступ к интернету для загрузки зависимостей.");
            System.exit(exitCode);
        }
    }

    /**
     * Проверяет, загружен ли класс javafx.application.Application в текущую JVM.
     */
    private static boolean isJavaFxAvailable() {
        try {
            Class.forName("javafx.application.Application", false, Launcher.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return false;
        }
    }

    /**
     * Ищет каталог с pom.xml, поднимаясь вверх от текущей рабочей директории.
     */
    private static Path findProjectRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.exists(current.resolve("pom.xml"))) {
                return current;
            }
            // На случай запуска из родительской папки над travel-planner
            Path sub = current.resolve("travel-planner");
            if (Files.exists(sub.resolve("pom.xml"))) {
                return sub;
            }
            current = current.getParent();
        }
        return null;
    }

    /**
     * Определяет команду запуска Maven (mvnw или системный mvn).
     */
    private static String resolveMavenCommand(Path projectRoot) {
        Path wrapper = projectRoot.resolve(IS_WINDOWS ? "mvnw.cmd" : "mvnw");
        if (Files.exists(wrapper)) {
            return wrapper.toAbsolutePath().toString();
        }
        return IS_WINDOWS ? "mvn.cmd" : "mvn";
    }

    /**
     * Запускает внешний процесс и транслирует его вывод в консоль.
     */
    private static int runProcess(List<String> command, Path workDir) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(workDir.toFile());
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }
            return process.waitFor();
        } catch (IOException e) {
            System.err.println("[Launcher] Не удалось запустить команду " + String.join(" ", command) + ": " + e.getMessage());
            return 1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 1;
        }
    }
}