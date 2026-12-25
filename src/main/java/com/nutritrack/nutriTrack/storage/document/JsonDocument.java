package com.nutritrack.nutriTrack.storage.document;

import java.time.Instant;

public record JsonDocument<T>(
        int schemaVersion,
        String documentType,
        String ownerGoogleId,
        Instant updatedAt,
        T data
) {
}