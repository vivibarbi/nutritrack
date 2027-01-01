package com.nutritrack.nutriTrack.controller;

import com.nutritrack.nutriTrack.auth.AuthenticatedUser;
import com.nutritrack.nutriTrack.model.DailyNutritionNeeds;
import com.nutritrack.nutriTrack.model.UserProfile;
import com.nutritrack.nutriTrack.service.CurrentUserService;
import com.nutritrack.nutriTrack.service.DailyNutritionNeedsService;
import com.nutritrack.nutriTrack.service.UserProfileService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {

    private final CurrentUserService currentUserService;
    private final UserProfileService profileService;
    private final DailyNutritionNeedsService nutritionNeedsService;

    public AccountController(
            CurrentUserService currentUserService,
            UserProfileService profileService,
            DailyNutritionNeedsService nutritionNeedsService) {
        this.currentUserService = currentUserService;
        this.profileService = profileService;
        this.nutritionNeedsService = nutritionNeedsService;
    }

    @GetMapping("/account")
    public String account(Model model) {

        AuthenticatedUser user = currentUserService.getCurrentUser();

        UserProfile profile = profileService.getProfile()
                .orElseGet(() -> new UserProfile(
                        null, null, null, null, null, null, null
                ));

        DailyNutritionNeeds dailyNeeds =
                nutritionNeedsService.calculate(profile);

        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        model.addAttribute("dailyNeeds", dailyNeeds);

        return "account";
    }
}
