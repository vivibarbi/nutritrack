package com.nutritrack.nutriTrack.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record MealEntry(
        UUID id,
        LocalDate date,
        String mealType,
        UUID foodId,
        String foodName,
        BigDecimal quantity,
        BigDecimal calories,
        BigDecimal protein,
        BigDecimal carbohydrates,
        BigDecimal fats,
        LocalDateTime createdAt
) {}