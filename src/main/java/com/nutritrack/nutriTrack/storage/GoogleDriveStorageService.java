package com.nutritrack.nutriTrack.storage;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GoogleDriveStorageService {

    private static final String DRIVE_API =
            "https://www.googleapis.com/drive/v3/files";

    private static final String UPLOAD_API =
            "https://www.googleapis.com/upload/drive/v3/files";

    private final RestClient restClient;
    private final GoogleDriveTokenService tokenService;

    public GoogleDriveStorageService(
            RestClient.Builder builder,
            GoogleDriveTokenService tokenService) {

        this.restClient = builder.build();
        this.tokenService = tokenService;
    }

    public String saveJson(String fileName, String json) {

        String fileId = findFileId(fileName);

        if (fileId != null) {
            restClient.patch()
                    .uri(UPLOAD_API + "/" + fileId + "?uploadType=media")
                    .header(HttpHeaders.AUTHORIZATION,
                            "Bearer " + tokenService.getAccessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(json)
                    .retrieve()
                    .toBodilessEntity();

            return fileId;
        }

        return createFile(fileName, json);
    }

    public String readJson(String fileName) {

        String fileId = findFileId(fileName);

        if (fileId == null) {
            return null;
        }

        return restClient.get()
                .uri(DRIVE_API + "/" + fileId + "?alt=media")
                .header(HttpHeaders.AUTHORIZATION,
                        "Bearer " + tokenService.getAccessToken())
                .retrieve()
                .body(String.class);
    }

    private String findFileId(String fileName) {

        DriveFileList response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("www.googleapis.com")
                        .path("/drive/v3/files")
                        .queryParam("spaces", "appDataFolder")
                        .queryParam("q",
                                "name = '" + fileName.replace("'", "\\'")
                                        + "' and trashed = false")
                        .queryParam("fields", "files(id,name)")
                        .build())
                .header(HttpHeaders.AUTHORIZATION,
                        "Bearer " + tokenService.getAccessToken())
                .retrieve()
                .body(DriveFileList.class);

        if (response == null || response.files() == null
                || response.files().isEmpty()) {
            return null;
        }

        return response.files().get(0).id();
    }

    private String createFile(String fileName, String json) {

        String boundary = "NutriTrack_" + UUID.randomUUID();

        String metadata = """
                {
                  "name": "%s",
                  "mimeType": "application/json",
                  "parents": ["appDataFolder"]
                }
                """.formatted(fileName);

        String body =
                "--" + boundary + "\r\n"
                + "Content-Type: application/json; charset=UTF-8\r\n\r\n"
                + metadata + "\r\n"
                + "--" + boundary + "\r\n"
                + "Content-Type: application/json; charset=UTF-8\r\n\r\n"
                + json + "\r\n"
                + "--" + boundary + "--";

        DriveFile created = restClient.post()
                .uri(UPLOAD_API + "?uploadType=multipart")
                .header(HttpHeaders.AUTHORIZATION,
                        "Bearer " + tokenService.getAccessToken())
                .contentType(MediaType.parseMediaType(
                        "multipart/related; boundary=" + boundary))
                .body(body.getBytes(StandardCharsets.UTF_8))
                .retrieve()
                .body(DriveFile.class);

        return created.id();
    }

    public record DriveFile(String id, String name) {}

    public record DriveFileList(List<DriveFile> files) {}

    public boolean exists(String fileName) {
        return findFileId(fileName) != null;
    }
}
