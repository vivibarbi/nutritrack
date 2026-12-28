package com.nutritrack.nutriTrack.controller;

import com.nutritrack.nutriTrack.dto.FoodRequest;
import com.nutritrack.nutriTrack.model.DailyNutritionNeeds;
import com.nutritrack.nutriTrack.model.Food;
import com.nutritrack.nutriTrack.model.UserProfile;
import com.nutritrack.nutriTrack.service.DailyNutritionNeedsService;
import com.nutritrack.nutriTrack.service.FoodService;
import com.nutritrack.nutriTrack.service.UserProfileService;

import jakarta.validation.Valid;

import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/foods")
public class FoodController {

    private final FoodService foodService;
    private final UserProfileService profileService;
    private final DailyNutritionNeedsService nutritionNeedsService;

    public FoodController(FoodService foodService,
        UserProfileService profileService,
        DailyNutritionNeedsService nutritionNeedsService) {
        this.foodService = foodService;
        this.profileService = profileService;
        this.nutritionNeedsService = nutritionNeedsService;
    }

    @GetMapping
    public String findAll(Model model) {
        model.addAttribute("foods",foodService.findAll());

        UserProfile profile = profileService.getProfile().orElse(null);
        DailyNutritionNeeds dailyNeeds = nutritionNeedsService.calculate(profile);

        model.addAttribute("dailyNeeds", dailyNeeds);

        return "foods";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("foodRequest", emptyRequest());
        model.addAttribute("formTitle", "Registrar alimento");
        model.addAttribute("formAction", "/foods");
        return "food-form";
    }

    private FoodRequest emptyRequest() {
        return new FoodRequest("", null, null, null, null);
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("foodRequest") FoodRequest request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Registrar alimento");
            model.addAttribute("formAction", "/foods");
            return "food-form";
        }

        foodService.create(request);

        redirectAttributes.addFlashAttribute(
            "success",
            "Alimento registrado correctamente"
        );

        return "redirect:/foods";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model) {

        Food food = foodService.findById(id);

        FoodRequest request = new FoodRequest(
            food.name(),
            food.calories(),
            food.protein(),
            food.carbohydrates(),
            food.fats()
        );

        model.addAttribute("foodRequest", request);
        model.addAttribute("formTitle", "Editar alimento");
        model.addAttribute("formAction", "/foods/" + id + "/edit");

        return "food-form";
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable UUID id,
            @Valid @ModelAttribute("foodRequest") FoodRequest request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Editar alimento");
            model.addAttribute("formAction", "/foods/" + id + "/edit");
            return "food-form";
        }

        foodService.update(id, request);

        redirectAttributes.addFlashAttribute(
            "success",
            "Alimento actualizado correctamente"
        );

        return "redirect:/foods";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id,RedirectAttributes redirectAttributes) {

        foodService.delete(id);

        redirectAttributes.addFlashAttribute(
            "success",
            "Alimento eliminado correctamente"
        );

        return "redirect:/foods";
    }
}