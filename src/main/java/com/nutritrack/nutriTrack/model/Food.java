package com.nutritrack.nutriTrack.model;

import java.math.BigDecimal;
import java.util.UUID;

public record Food(
    UUID id,
    String name,
    BigDecimal calories,
    BigDecimal protein,
    BigDecimal carbohydrates,
    BigDecimal fats
) {}
