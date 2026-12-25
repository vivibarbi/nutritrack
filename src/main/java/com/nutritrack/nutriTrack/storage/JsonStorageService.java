package com.nutritrack.nutriTrack.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class JsonStorageService {

    private final JsonMapper jsonMapper;

    public JsonStorageService(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public <T> void write(Path path, T data) {
        try {
            Path parent = path.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(path.toFile(), data);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error al acceder al archivo: " + path, e
            );
        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Error al convertir los datos a JSON: " + path, e
            );
        }
    }

    public <T> T read(Path path, Class<T> type) {
        try {
            return jsonMapper.readValue(path.toFile(), type);

        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Error al interpretar el JSON: " + path, e
            );
        }
    }

    public <T> T read(Path path,tools.jackson.core.type.TypeReference<T> type) {
        try {
            return jsonMapper.readValue(path.toFile(), type);

        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Error al interpretar el JSON: " + path, e
            );
        }
    }
}