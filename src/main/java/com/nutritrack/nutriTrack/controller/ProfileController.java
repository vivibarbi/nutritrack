package com.nutritrack.nutriTrack.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.nutritrack.nutriTrack.model.UserProfile;
import com.nutritrack.nutriTrack.service.UserProfileService;

@Controller
public class ProfileController {

    private final UserProfileService profileService;

    public ProfileController(UserProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/profile")
    public String showProfile(Model model) {

        UserProfile profile = profileService.getProfile()
                .orElseGet(() -> new UserProfile(
                        null, null, null, null, null, null, null
                ));

        model.addAttribute("profile", profile);

        return "profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@ModelAttribute UserProfile profile) {

        profileService.saveProfile(profile);

        return "redirect:/account";
    }
}
