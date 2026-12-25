package com.nutritrack.nutriTrack.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.nutritrack.nutriTrack.model.Food;
import com.nutritrack.nutriTrack.service.CurrentUserService;
import com.nutritrack.nutriTrack.storage.GoogleDriveStorageService;
import com.nutritrack.nutriTrack.storage.document.JsonDocument;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class JsonFoodRepository implements FoodRepository {

    private final CurrentUserService currentUserService;
    private final GoogleDriveStorageService driveStorage;
    private final JsonMapper jsonMapper;

    private final TypeReference<JsonDocument<List<Food>>> documentType =
            new TypeReference<>() {};

    public JsonFoodRepository(
            GoogleDriveStorageService driveStorage,
            CurrentUserService currentUserService,
            JsonMapper jsonMapper) {

        this.driveStorage = driveStorage;
        this.currentUserService = currentUserService;
        this.jsonMapper = jsonMapper;
    }

    private String currentGoogleId() {
        return currentUserService.getCurrentUser().googleId();
    }

    private String currentFileName() {
        return "foods-" + currentGoogleId() + ".json";
    }

    @Override
    public List<Food> findAll() {
        return readDocument().data();
    }

    @Override
    public Optional<Food> findById(UUID id) {
        return findAll().stream()
                .filter(food -> food.id().equals(id))
                .findFirst();
    }

    @Override
    public Food save(Food food) {
        List<Food> foods = new ArrayList<>(findAll());

        foods.removeIf(existing -> existing.id().equals(food.id()));
        foods.add(food);

        writeFoods(foods);
        return food;
    }

    @Override
    public void deleteById(UUID id) {
        List<Food> foods = new ArrayList<>(findAll());

        foods.removeIf(food -> food.id().equals(id));

        writeFoods(foods);
    }

    private JsonDocument<List<Food>> readDocument() {
        try {
            // Primero buscar el documento en Google Drive
            String json = driveStorage.readJson(currentFileName());

            if (json != null) {
                return jsonMapper.readValue(json, documentType);
            }

            // Si no existe en Drive, buscar el archivo local antiguo
            Path legacyFile = Path.of(
                    "data", "users", currentGoogleId(), "foods.json"
            );

            if (Files.exists(legacyFile)) {
                JsonDocument<List<Food>> legacy =
                        jsonMapper.readValue(
                                Files.readString(legacyFile),
                                documentType
                        );

                // Crear documento asociado al usuario actual
                JsonDocument<List<Food>> migrated = new JsonDocument<>(
                        1,
                        "foods",
                        currentGoogleId(),
                        Instant.now(),
                        legacy.data() != null ? legacy.data() : new ArrayList<>()
                );

                // Guardarlo en Google Drive
                writeDocument(migrated);

                return migrated;
            }

            // Usuario nuevo: colección vacía
            return new JsonDocument<>(
                    1,
                    "foods",
                    currentGoogleId(),
                    Instant.now(),
                    new ArrayList<>()
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Error leyendo los alimentos del usuario", e
            );
        }
    }

    private void writeFoods(List<Food> foods) {

        JsonDocument<List<Food>> document = new JsonDocument<>(
                1,
                "foods",
                currentGoogleId(),
                Instant.now(),
                foods
        );

        writeDocument(document);
    }

    private void writeDocument(JsonDocument<List<Food>> document) {

        try {
            String json = jsonMapper.writeValueAsString(document);
            driveStorage.saveJson(currentFileName(), json);

        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Error al convertir los alimentos a JSON", e);
        }
    }
}
