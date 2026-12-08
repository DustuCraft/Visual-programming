package kz.atu.app;

import kz.atu.app.repository.JsonTripRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTripRepositoryTest {
    @TempDir
    Path dir;

    @Test
    void missingFileGivesEmptyList() {
        JsonTripRepository repo = new JsonTripRepository(dir.resolve("none.json"));
        assertFalse(repo.exists());
        assertTrue(repo.load().isEmpty());
    }

    @Test
    void corruptedFileDoesNotCrashApplication() throws IOException {
        Path file = dir.resolve("trips.json");
        Files.writeString(file, "{ это не json");
        JsonTripRepository repo = new JsonTripRepository(file);
        assertTrue(repo.load().isEmpty());
        assertTrue(Files.exists(dir.resolve("trips.json.bak")), "должна остаться резервная копия");
    }

    @Test
    void saveCreatesMissingDirectories() {
        Path file = dir.resolve("a").resolve("b").resolve("trips.json");
        JsonTripRepository repo = new JsonTripRepository(file);
        repo.save(java.util.List.of());
        assertTrue(Files.exists(file));
        assertEquals(0, repo.load().size());
    }
}
