package com.nutritrack.nutriTrack.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.nutritrack.nutriTrack.model.UserProfile;
import com.nutritrack.nutriTrack.service.CurrentUserService;
import com.nutritrack.nutriTrack.storage.GoogleDriveStorageService;
import com.nutritrack.nutriTrack.storage.document.JsonDocument;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class JsonUserProfileRepository implements UserProfileRepository {

    private final CurrentUserService currentUserService;
    private final GoogleDriveStorageService driveStorage;
    private final JsonMapper jsonMapper;

    private final TypeReference<JsonDocument<UserProfile>> documentType =
            new TypeReference<>() {};

    public JsonUserProfileRepository(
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
        return "profile-" + currentGoogleId() + ".json";
    }

    @Override
    public Optional<UserProfile> findProfile() {
        try {
            String json = driveStorage.readJson(currentFileName());

            if (json == null) {
                return Optional.empty();
            }

            JsonDocument<UserProfile> document =
                    jsonMapper.readValue(json, documentType);

            return Optional.ofNullable(document.data());

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Error leyendo el perfil nutricional", e);
        }
    }

    @Override
    public UserProfile save(UserProfile profile) {

        JsonDocument<UserProfile> document = new JsonDocument<>(
                1,
                "user-profile",
                currentGoogleId(),
                Instant.now(),
                profile
        );

        try {
            String json = jsonMapper.writeValueAsString(document);

            driveStorage.saveJson(currentFileName(), json);

            return profile;

        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Error convirtiendo el perfil a JSON", e);
        }
    }
}
