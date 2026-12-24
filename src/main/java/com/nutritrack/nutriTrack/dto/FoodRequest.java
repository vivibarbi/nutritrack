package com.nutritrack.nutriTrack.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record FoodRequest(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    String name,

    @NotNull(message = "Las calorías son obligatorias")
    @DecimalMin(value = "0.0", message = "Las calorías no pueden ser negativas")
    BigDecimal calories,

    @NotNull(message = "Las proteínas son obligatorias")
    @DecimalMin(value = "0.0", message = "Las proteínas no pueden ser negativas")
    BigDecimal protein,

    @NotNull(message = "Los carbohidratos son obligatorios")
    @DecimalMin(value = "0.0", message = "Los carbohidratos no pueden ser negativos")
    BigDecimal carbohydrates,

    @NotNull(message = "Las grasas son obligatorias")
    @DecimalMin(value = "0.0", message = "Las grasas no pueden ser negativas")
    BigDecimal fats

) {}
