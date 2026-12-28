package com.nutritrack.nutriTrack.model;

public record DailyNutritionNeeds(
        double calories,
        double protein,
        double carbohydrates,
        double fats,
        boolean available,
        String message
) {}
