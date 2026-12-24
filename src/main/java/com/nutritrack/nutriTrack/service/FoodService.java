package com.nutritrack.nutriTrack.service;

import com.nutritrack.nutriTrack.dto.FoodRequest;
import com.nutritrack.nutriTrack.model.Food;
import com.nutritrack.nutriTrack.repository.FoodRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class FoodService {

    private final FoodRepository foodRepository;

    public FoodService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public List<Food> findAll() {
        return foodRepository.findAll();
    }

    public Food findById(UUID id) {
        return foodRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Alimento no encontrado")
                );
    }

    public Food create(FoodRequest request) {
        Food food = new Food(
            UUID.randomUUID(),
            request.name(),
            request.calories(),
            request.protein(),
            request.carbohydrates(),
            request.fats()
        );

        return foodRepository.save(food);
    }

    public Food update(UUID id, FoodRequest request) {
        Food existing = findById(id);

        Food updated = new Food(
            existing.id(),
            request.name(),
            request.calories(),
            request.protein(),
            request.carbohydrates(),
            request.fats()
        );

        return foodRepository.save(updated);
    }

    public void delete(UUID id) {
        findById(id);
        foodRepository.deleteById(id);
    }
}