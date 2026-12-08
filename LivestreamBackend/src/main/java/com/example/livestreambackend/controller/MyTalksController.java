package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.SpeakerAccountService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * "Mine foredrag": the videos of the speaker profile the logged-in account is linked to (user story B).
 * Requires login. If the account is not linked, the page explains how to become linked.
 */
@Controller
public class MyTalksController {

    private final SpeakerAccountService speakerAccountService;

    public MyTalksController(SpeakerAccountService speakerAccountService) {
        this.speakerAccountService = speakerAccountService;
    }

    @GetMapping("/my-talks")
    public String showMyTalks(Authentication authentication, Model model) {
        model.addAttribute("talks", speakerAccountService.getMyTalks(authentication.getName()));
        return "my-talks";
    }
}
