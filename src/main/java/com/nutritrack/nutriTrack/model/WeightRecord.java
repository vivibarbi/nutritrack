package com.nutritrack.nutriTrack.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record WeightRecord(
        UUID id,
        BigDecimal weight,
        LocalDate date
) {
    public WeightRecord {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}
