package com.nutritrack.nutriTrack.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.nutritrack.nutriTrack.model.Food;
import com.nutritrack.nutriTrack.model.MealEntry;
import com.nutritrack.nutriTrack.model.MealRequest;
import com.nutritrack.nutriTrack.repository.MealRepository;

@Service
public class MealService {

    private final MealRepository mealRepository;
    private final FoodService foodService;

    public MealService(
            MealRepository mealRepository,
            FoodService foodService) {
        this.mealRepository = mealRepository;
        this.foodService = foodService;
    }

    public List<MealEntry> findAll() {
        return mealRepository.findAll();
    }

    public List<MealEntry> findByDate(java.time.LocalDate date) {
        return mealRepository.findByDate(date);
    }

    public MealEntry findById(UUID id) {
        return mealRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Registro de comida no encontrado"));
    }

    public MealEntry create(MealRequest request) {
        Food food = foodService.findById(request.foodId());

        BigDecimal factor = request.quantity()
                .divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);

        MealEntry entry = new MealEntry(
                UUID.randomUUID(),
                request.date(),
                request.mealType(),
                food.id(),
                food.name(),
                request.quantity(),
                calculate(food.calories(), factor),
                calculate(food.protein(), factor),
                calculate(food.carbohydrates(), factor),
                calculate(food.fats(), factor),
                LocalDateTime.now()
        );

        return mealRepository.save(entry);
    }

    public void delete(UUID id) {
        findById(id);
        mealRepository.deleteById(id);
    }

    private BigDecimal calculate(BigDecimal value, BigDecimal factor) {
        return value.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }
}