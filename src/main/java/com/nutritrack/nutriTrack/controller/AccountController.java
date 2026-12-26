package com.nutritrack.nutriTrack.controller;

import com.nutritrack.nutriTrack.service.UserProfileService;
import com.nutritrack.nutriTrack.auth.AuthenticatedUser;
import com.nutritrack.nutriTrack.model.UserProfile;
import com.nutritrack.nutriTrack.service.CurrentUserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {

    private final CurrentUserService currentUserService;
    private final UserProfileService profileService;

    public AccountController(CurrentUserService currentUserService,
        UserProfileService profileService
    ) {
        this.currentUserService = currentUserService;
        this.profileService = profileService;
    }

    @GetMapping("/account")
    public String account(Model model) {

        AuthenticatedUser user = currentUserService.getCurrentUser();

        model.addAttribute("user", user);

        model.addAttribute("profile", profileService.getProfile()
        .orElseGet(() -> new UserProfile(null, null, null, null, null, null, null)));

        return "account";
    }
}