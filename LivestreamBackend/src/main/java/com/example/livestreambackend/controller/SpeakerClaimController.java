package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.ClaimState;
import com.example.livestreambackend.dto.SpeakerClaimForm;
import com.example.livestreambackend.exception.SpeakerClaimException;
import com.example.livestreambackend.service.SpeakerAccountService;
import com.example.livestreambackend.service.VideoSearchService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * "Er det dig? Gør krav på profilen" (user story C): a logged-in user asks the admin to link
 * their account to a speaker profile. Requires login: "/speakers/{id}/claim" has two parts after /speakers,
 * so "/speakers/*" in permitAll does not cover it. A guest is sent to the login page and back here afterwards.
 */
@Controller
public class SpeakerClaimController {

    private final SpeakerAccountService speakerAccountService;
    private final VideoSearchService videoSearchService;

    public SpeakerClaimController(SpeakerAccountService speakerAccountService, VideoSearchService videoSearchService) {
        this.speakerAccountService = speakerAccountService;
        this.videoSearchService = videoSearchService;
    }

    @GetMapping("/speakers/{speakerId}/claim")
    public String showClaimForm(@PathVariable Long speakerId, Authentication authentication, Model model) {
        ClaimState state = speakerAccountService.getClaimState(authentication.getName(), speakerId);
        if (state != ClaimState.CAN_CLAIM) {
            // The profile page explains why (already linked, e-mail not verified, request already sent ...)
            return "redirect:/speakers/" + speakerId;
        }
        model.addAttribute("form", new SpeakerClaimForm());
        addPageAttributes(speakerId, model);
        return "speaker-claim";
    }

    @PostMapping("/speakers/{speakerId}/claim")
    public String requestClaim(@PathVariable Long speakerId,
                               @Valid @ModelAttribute("form") SpeakerClaimForm form,
                               BindingResult bindingResult,
                               Authentication authentication,
                               Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                speakerAccountService.requestClaim(authentication.getName(), speakerId, form.getMessage());
                return "redirect:/speakers/" + speakerId + "?claimed";
            } catch (SpeakerClaimException e) {
                bindingResult.reject("claim", e.getMessage());
            }
        }
        addPageAttributes(speakerId, model);
        return "speaker-claim";
    }

    private void addPageAttributes(Long speakerId, Model model) {
        model.addAttribute("speaker", videoSearchService.getSpeakerProfile(speakerId));
    }
}
