package com.nutritrack.nutriTrack.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.nutritrack.nutriTrack.model.MealRequest;
import com.nutritrack.nutriTrack.model.UserProfile;
import com.nutritrack.nutriTrack.model.DailyNutritionNeeds;
import com.nutritrack.nutriTrack.service.FoodService;
import com.nutritrack.nutriTrack.service.MealService;
import com.nutritrack.nutriTrack.service.UserProfileService;
import com.nutritrack.nutriTrack.service.DailyNutritionNeedsService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/meals")
public class MealController {

    private final MealService mealService;
    private final FoodService foodService;
    private final UserProfileService profileService;
    private final DailyNutritionNeedsService nutritionNeedsService;

    public MealController(
            MealService mealService,
            FoodService foodService,
            UserProfileService profileService,
            DailyNutritionNeedsService nutritionNeedsService) {

        this.mealService = mealService;
        this.foodService = foodService;
        this.profileService = profileService;
        this.nutritionNeedsService = nutritionNeedsService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        LocalDate selectedDate = date != null ? date : LocalDate.now();

        var meals = mealService.findByDate(selectedDate);

        BigDecimal totalCalories = sum(
                meals.stream().map(m -> m.calories()).toList());

        BigDecimal totalProtein = sum(
                meals.stream().map(m -> m.protein()).toList());

        BigDecimal totalCarbohydrates = sum(
                meals.stream().map(m -> m.carbohydrates()).toList());

        BigDecimal totalFats = sum(
                meals.stream().map(m -> m.fats()).toList());

        model.addAttribute("meals", meals);
        model.addAttribute("foods", foodService.findAll());
        model.addAttribute("selectedDate", selectedDate);

        model.addAttribute("totalCalories", totalCalories);
        model.addAttribute("totalProtein", totalProtein);
        model.addAttribute("totalCarbohydrates", totalCarbohydrates);
        model.addAttribute("totalFats", totalFats);

        // Obtener objetivos diarios del perfil
        UserProfile profile = profileService.getProfile().orElse(null);
        DailyNutritionNeeds dailyNeeds =
                nutritionNeedsService.calculate(profile);

        model.addAttribute("dailyNeeds", dailyNeeds);

        // Comparar consumo con objetivos
        if (dailyNeeds.available()) {

            addComparison(model, "calories",
                    totalCalories, dailyNeeds.calories());

            addComparison(model, "protein",
                    totalProtein, dailyNeeds.protein());

            addComparison(model, "carbohydrates",
                    totalCarbohydrates, dailyNeeds.carbohydrates());

            addComparison(model, "fats",
                    totalFats, dailyNeeds.fats());
        }

        model.addAttribute("mealRequest", new MealRequest(
                selectedDate, "BREAKFAST", null, null));

        return "meals/list";
    }

    private void addComparison(
            Model model,
            String name,
            BigDecimal consumed,
            double targetValue) {

        BigDecimal target = BigDecimal.valueOf(targetValue);
        BigDecimal difference = target.subtract(consumed);

        boolean exceeded = difference.compareTo(BigDecimal.ZERO) < 0;

        BigDecimal remaining = exceeded
                ? BigDecimal.ZERO
                : difference;

        BigDecimal overAmount = exceeded
                ? difference.abs()
                : BigDecimal.ZERO;

        int percentage = target.compareTo(BigDecimal.ZERO) > 0
                ? consumed.multiply(BigDecimal.valueOf(100))
                    .divide(target, 0, java.math.RoundingMode.HALF_UP)
                    .intValue()
                : 0;

        model.addAttribute(name + "Target", target);
        model.addAttribute(name + "Remaining", remaining);
        model.addAttribute(name + "Exceeded", exceeded);
        model.addAttribute(name + "OverAmount", overAmount);
        model.addAttribute(name + "Percentage", percentage);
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
    public String delete(
            @PathVariable UUID id,
            @RequestParam LocalDate date) {

        mealService.delete(id);
        return "redirect:/meals?date=" + date;
    }

    private BigDecimal sum(java.util.List<BigDecimal> values) {
        return values.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
