package com.nutritrack.nutriTrack.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.nutritrack.nutriTrack.model.MealEntry;

public interface MealRepository {

    List<MealEntry> findAll();

    List<MealEntry> findByDate(LocalDate date);

    Optional<MealEntry> findById(UUID id);

    MealEntry save(MealEntry mealEntry);

    void deleteById(UUID id);
}