package com.nutritrack.nutriTrack.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.nutritrack.nutriTrack.auth.AuthenticatedUser;
import com.nutritrack.nutriTrack.model.MealEntry;
import com.nutritrack.nutriTrack.service.CurrentUserService;
import com.nutritrack.nutriTrack.storage.GoogleDriveStorageService;
import com.nutritrack.nutriTrack.storage.document.JsonDocument;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class JsonMealRepository implements MealRepository {

    private final GoogleDriveStorageService driveStorage;
    private final CurrentUserService currentUserService;
    private final JsonMapper jsonMapper;

    private final TypeReference<JsonDocument<List<MealEntry>>> documentType =
            new TypeReference<>() {};

    public JsonMealRepository(
            GoogleDriveStorageService driveStorage,
            CurrentUserService currentUserService,
            JsonMapper jsonMapper) {
        this.driveStorage = driveStorage;
        this.currentUserService = currentUserService;
        this.jsonMapper = jsonMapper;
    }

    private String currentFileName() {
        return "meals-" + currentUserService.getCurrentUser().googleId() + ".json";
    }

    private JsonDocument<List<MealEntry>> readDocument() {
        try {
            String json = driveStorage.readJson(currentFileName());

            if (json == null) {
                return new JsonDocument<>(
                        1, "meals",
                        currentUserService.getCurrentUser().googleId(),
                        Instant.now(),
                        new ArrayList<>()
                );
            }

            return jsonMapper.readValue(json, documentType);

        } catch (Exception e) {
            throw new IllegalStateException("Error leyendo comidas", e);
        }
    }

    private void writeDocument(List<MealEntry> meals) {
        try {
            JsonDocument<List<MealEntry>> document = new JsonDocument<>(
                    1,
                    "meals",
                    currentUserService.getCurrentUser().googleId(),
                    Instant.now(),
                    meals
            );

            driveStorage.saveJson(
                    currentFileName(),
                    jsonMapper.writeValueAsString(document)
            );

        } catch (Exception e) {
            throw new IllegalStateException("Error guardando comidas", e);
        }
    }

    @Override
    public List<MealEntry> findAll() {
        return new ArrayList<>(readDocument().data());
    }

    @Override
    public List<MealEntry> findByDate(LocalDate date) {
        return findAll().stream()
                .filter(meal -> meal.date().equals(date))
                .toList();
    }

    @Override
    public Optional<MealEntry> findById(UUID id) {
        return findAll().stream()
                .filter(meal -> meal.id().equals(id))
                .findFirst();
    }

    @Override
    public MealEntry save(MealEntry mealEntry) {
        List<MealEntry> meals = findAll();

        meals.removeIf(meal -> meal.id().equals(mealEntry.id()));
        meals.add(mealEntry);

        writeDocument(meals);
        return mealEntry;
    }

    @Override
    public void deleteById(UUID id) {
        List<MealEntry> meals = findAll();
        meals.removeIf(meal -> meal.id().equals(id));
        writeDocument(meals);
    }
}