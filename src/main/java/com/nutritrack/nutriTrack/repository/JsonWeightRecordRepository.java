package com.nutritrack.nutriTrack.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.nutritrack.nutriTrack.model.WeightRecord;
import com.nutritrack.nutriTrack.service.CurrentUserService;
import com.nutritrack.nutriTrack.storage.GoogleDriveStorageService;
import com.nutritrack.nutriTrack.storage.document.JsonDocument;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class JsonWeightRecordRepository implements WeightRecordRepository {

    private final CurrentUserService currentUserService;
    private final GoogleDriveStorageService driveStorage;
    private final JsonMapper jsonMapper;

    private final TypeReference<JsonDocument<List<WeightRecord>>> documentType =
            new TypeReference<>() {};

    public JsonWeightRecordRepository(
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
        return "weight-records-" + currentGoogleId() + ".json";
    }

    @Override
    public List<WeightRecord> findAll() {
        return readDocument().data();
    }

    @Override
    public boolean existsByDate(LocalDate date) {
        return findAll().stream()
                .anyMatch(record -> record.date().equals(date));
    }

    @Override
    public WeightRecord save(WeightRecord record) {
        List<WeightRecord> records = new ArrayList<>(findAll());

        records.removeIf(existing -> existing.id().equals(record.id()));
        records.add(record);

        writeRecords(records);

        return record;
    }

    @Override
    public void deleteById(UUID id) {
        List<WeightRecord> records = new ArrayList<>(findAll());

        records.removeIf(record -> record.id().equals(id));

        writeRecords(records);
    }

    private JsonDocument<List<WeightRecord>> readDocument() {
        try {
            String json = driveStorage.readJson(currentFileName());

            if (json != null) {
                JsonDocument<List<WeightRecord>> document =
                        jsonMapper.readValue(json, documentType);

                if (document.data() != null) {
                    return document;
                }
            }

            return new JsonDocument<>(
                    1,
                    "weight-records",
                    currentGoogleId(),
                    Instant.now(),
                    new ArrayList<>()
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Error leyendo el historial de peso del usuario", e
            );
        }
    }

    private void writeRecords(List<WeightRecord> records) {

        JsonDocument<List<WeightRecord>> document = new JsonDocument<>(
                1,
                "weight-records",
                currentGoogleId(),
                Instant.now(),
                records
        );

        try {
            String json = jsonMapper.writeValueAsString(document);
            driveStorage.saveJson(currentFileName(), json);

        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Error al convertir los registros de peso a JSON", e
            );
        }
    }
}
