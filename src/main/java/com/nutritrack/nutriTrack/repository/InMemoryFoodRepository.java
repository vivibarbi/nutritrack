package com.nutritrack.nutriTrack.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.nutritrack.nutriTrack.model.Food;

//@Repository
public class InMemoryFoodRepository implements FoodRepository{
    
    private final List<Food> foods = new ArrayList<>();

    public InMemoryFoodRepository() {
        foods.add(new Food(
            UUID.randomUUID(),
            "Pechuga de pollo",
            new BigDecimal("165"),
            new BigDecimal("31"),
            new BigDecimal("0"),
            new BigDecimal("3.6")
        ));
    }

    @Override
    public List<Food> findAll() {
        return List.copyOf(foods);
    }

    @Override
    public Optional<Food> findById(UUID id) {
        return foods.stream()
                .filter(food -> food.id().equals(id))
                .findFirst();
    }

    @Override
    public Food save(Food food) {
        Optional<Food> existing = findById(food.id());

        if (existing.isPresent()) {
            foods.remove(existing.get());
        }

        foods.add(food);

        return food;
    }

    @Override
    public void deleteById(UUID id) {
        foods.removeIf(food -> food.id().equals(id));
    }
}
