package com.nutritrack.nutriTrack.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public record MealRequest(
        @NotNull LocalDate date,
        @NotBlank String mealType,
        @NotNull UUID foodId,
        @NotNull @DecimalMin("0.01") BigDecimal quantity
) {}