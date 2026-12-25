package com.nutritrack.nutriTrack.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.nutritrack.nutriTrack.model.MealRequest;
import com.nutritrack.nutriTrack.service.FoodService;
import com.nutritrack.nutriTrack.service.MealService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/meals")
public class MealController {

    private final MealService mealService;
    private final FoodService foodService;

    public MealController(MealService mealService, FoodService foodService) {
        this.mealService = mealService;
        this.foodService = foodService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        LocalDate selectedDate = date != null ? date : LocalDate.now();

        var meals = mealService.findByDate(selectedDate);

        model.addAttribute("meals", meals);
        model.addAttribute("foods", foodService.findAll());
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("totalCalories", meals.stream()
                .map(m -> m.calories())
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        model.addAttribute("totalProtein", sum(meals.stream()
                .map(m -> m.protein()).toList()));
        model.addAttribute("totalCarbohydrates", sum(meals.stream()
                .map(m -> m.carbohydrates()).toList()));
        model.addAttribute("totalFats", sum(meals.stream()
                .map(m -> m.fats()).toList()));

        model.addAttribute("mealRequest", new MealRequest(
                selectedDate, "BREAKFAST", null, null));

        return "meals/list";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute MealRequest mealRequest,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return list(mealRequest.date(), model);
        }

        mealService.create(mealRequest);
        return "redirect:/meals?date=" + mealRequest.date();
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id,
                         @RequestParam LocalDate date) {
        mealService.delete(id);
        return "redirect:/meals?date=" + date;
    }

    private java.math.BigDecimal sum(
            java.util.List<java.math.BigDecimal> values) {
        return values.stream()
                .reduce(java.math.BigDecimal.ZERO,
                        java.math.BigDecimal::add);
    }
}