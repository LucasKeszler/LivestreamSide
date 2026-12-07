package com.example.livestreambackend.controller;

import com.example.livestreambackend.exception.SpeakerClaimException;
import com.example.livestreambackend.service.SpeakerAccountService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin: the "Gør krav på profilen" requests that wait for a decision (user story C).
 * Approving links the account to the speaker profile; both approving and rejecting sends the user a mail.
 */
@Controller
@RequestMapping("/admin/speaker-claims")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSpeakerClaimController {

    private final SpeakerAccountService speakerAccountService;

    public AdminSpeakerClaimController(SpeakerAccountService speakerAccountService) {
        this.speakerAccountService = speakerAccountService;
    }

    @GetMapping
    public String showClaims(Model model) {
        model.addAttribute("claims", speakerAccountService.getPendingClaims());
        return "admin/speaker-claims";
    }

    @PostMapping("/{claimId}/approve")
    public String approve(@PathVariable Long claimId, RedirectAttributes redirectAttributes) {
        try {
            speakerAccountService.approveClaim(claimId);
            return "redirect:/admin/speaker-claims?approved";
        } catch (SpeakerClaimException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Anmodningen er allerede behandlet.");
        }
        return "redirect:/admin/speaker-claims";
    }

    @PostMapping("/{claimId}/reject")
    public String reject(@PathVariable Long claimId, RedirectAttributes redirectAttributes) {
        try {
            speakerAccountService.rejectClaim(claimId);
            return "redirect:/admin/speaker-claims?rejected";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Anmodningen er allerede behandlet.");
        }
        return "redirect:/admin/speaker-claims";
    }
}
