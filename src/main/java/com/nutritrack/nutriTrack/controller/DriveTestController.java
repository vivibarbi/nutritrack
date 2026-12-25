package com.nutritrack.nutriTrack.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nutritrack.nutriTrack.storage.GoogleDriveStorageService;

@RestController
public class DriveTestController {

    private final GoogleDriveStorageService driveStorage;

    public DriveTestController(GoogleDriveStorageService driveStorage) {
        this.driveStorage = driveStorage;
    }

    @GetMapping("/drive-test")
    public Map<String, String> testDrive() {

        String json = """
                {
                    "application": "NutriTrack",
                    "message": "Google Drive funciona correctamente :)"
                }
                """;

        String fileId = driveStorage.saveJson("test.json", json);
        String content = driveStorage.readJson("test.json");

        return Map.of(
                "status", "SUCCESS",
                "fileId", fileId,
                "content", content
        );
    }
}
