package com.nutritrack.nutriTrack.controller;

import com.nutritrack.nutriTrack.auth.AuthenticatedUser;
import com.nutritrack.nutriTrack.service.CurrentUserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {

    private final CurrentUserService currentUserService;

    public AccountController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @GetMapping("/account")
    public String account(Model model) {

        AuthenticatedUser user = currentUserService.getCurrentUser();

        model.addAttribute("user", user);

        return "account";
    }
}