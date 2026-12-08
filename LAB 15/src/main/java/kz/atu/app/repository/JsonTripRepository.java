package kz.atu.app.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import kz.atu.app.model.Trip;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Хранение путёвок в JSON-файле (UTF-8). Запись выполняется через временный файл. */
public class JsonTripRepository implements TripRepository {
    private final Path file;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .setPrettyPrinting()
            .create();

    public JsonTripRepository(Path file) {
        this.file = file;
    }

    @Override
    public boolean exists() {
        return Files.exists(file);
    }

    @Override
    public List<Trip> load() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Trip[] array = gson.fromJson(reader, Trip[].class);
            List<Trip> result = new ArrayList<>();
            if (array != null) {
                for (Trip t : array) {
                    if (t != null) {
                        result.add(t);
                    }
                }
            }
            return result;
        } catch (JsonParseException | DateTimeParseException e) {
            // файл повреждён: сохраняем копию и начинаем с пустого списка, приложение не падает
            backupCorruptedFile();
            return new ArrayList<>();
        } catch (IOException e) {
            throw new RepositoryException("Не удалось прочитать файл данных: " + file, e);
        }
    }

    @Override
    public void save(List<Trip> trips) {
        try {
            Path dir = file.toAbsolutePath().getParent();
            Files.createDirectories(dir);
            Path tmp = dir.resolve(file.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                gson.toJson(trips, writer);
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RepositoryException("Не удалось сохранить данные в файл: " + file, e);
        }
    }

    private void backupCorruptedFile() {
        try {
            Files.move(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // резервная копия — best effort
        }
    }
}
