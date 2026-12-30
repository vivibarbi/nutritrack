package com.nutritrack.nutriTrack.controller;

import com.nutritrack.nutriTrack.service.CurrentUserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WeightPageController {

    private final CurrentUserService currentUserService;

    public WeightPageController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @GetMapping("/mipeso")
    public String myWeight(Model model) {
        model.addAttribute("user", currentUserService.getCurrentUser());
        return "mipeso";
    }
}
