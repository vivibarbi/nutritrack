package com.nutritrack.nutriTrack.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.nutritrack.nutriTrack.model.Food;

public interface FoodRepository {
    List<Food> findAll();

    Optional<Food> findById(UUID id);

    Food save(Food food);

    void deleteById(UUID id);
}
