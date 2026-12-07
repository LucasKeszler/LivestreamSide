package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.SpeakerForm;
import com.example.livestreambackend.exception.SpeakerAlreadyExistsException;
import com.example.livestreambackend.exception.SpeakerEmailInUseException;
import com.example.livestreambackend.service.SpeakerAccountService;
import com.example.livestreambackend.service.SpeakerService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Admin: create and edit speaker profiles. A profile is created here first;
 * afterwards it can be chosen in the search field when a video is added (AdminVideoController).
 *
 * @PreAuthorize applies to every method in the class, so only ADMIN has access.
 */
@Controller
@RequestMapping("/admin/speakers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSpeakerController {

    private final SpeakerService speakerService;
    private final SpeakerAccountService speakerAccountService;

    public AdminSpeakerController(SpeakerService speakerService, SpeakerAccountService speakerAccountService) {
        this.speakerService = speakerService;
        this.speakerAccountService = speakerAccountService;
    }

    @GetMapping
    public String showSpeakers(Model model) {
        model.addAttribute("form", new SpeakerForm());
        model.addAttribute("speakers", speakerService.findAllForAdmin());
        return "admin/speakers";
    }

    @PostMapping
    public String createSpeaker(@Valid @ModelAttribute("form") SpeakerForm form,
                                BindingResult bindingResult,
                                Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                speakerService.createSpeaker(form);
                return "redirect:/admin/speakers?created";
            } catch (SpeakerAlreadyExistsException e) {
                bindingResult.rejectValue("name", "duplicate", e.getMessage());
            } catch (SpeakerEmailInUseException e) {
                bindingResult.rejectValue("email", "duplicate", e.getMessage());
            }
        }
        // Show the page again with the errors and the existing speakers
        model.addAttribute("speakers", speakerService.findAllForAdmin());
        return "admin/speakers";
    }

    @GetMapping("/{speakerId}/edit")
    public String showEditForm(@PathVariable Long speakerId, Model model) {
        model.addAttribute("form", speakerService.getEditForm(speakerId));
        addEditPageAttributes(speakerId, model);
        return "admin/speaker-edit";
    }

    @PostMapping("/{speakerId}/edit")
    public String updateSpeaker(@PathVariable Long speakerId,
                                @Valid @ModelAttribute("form") SpeakerForm form,
                                BindingResult bindingResult,
                                Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                speakerService.updateSpeaker(speakerId, form);
                return "redirect:/admin/speakers?updated";
            } catch (SpeakerAlreadyExistsException e) {
                bindingResult.rejectValue("name", "duplicate", e.getMessage());
            } catch (SpeakerEmailInUseException e) {
                bindingResult.rejectValue("email", "duplicate", e.getMessage());
            }
        }
        addEditPageAttributes(speakerId, model);
        return "admin/speaker-edit";
    }

    /**
     * Removes the link between the speaker profile and its account, e.g. if the admin approved the wrong person.
     * The account itself is kept; it just loses "Mine foredrag" and free access to the speaker's videos.
     */
    @PostMapping("/{speakerId}/unlink")
    public String unlinkAccount(@PathVariable Long speakerId) {
        speakerAccountService.unlinkSpeaker(speakerId);
        return "redirect:/admin/speakers/" + speakerId + "/edit?unlinked";
    }

    private void addEditPageAttributes(Long speakerId, Model model) {
        model.addAttribute("speakerId", speakerId);
        // null if no account is linked to the profile
        model.addAttribute("linkedAccountEmail", speakerService.getLinkedAccountEmail(speakerId));
    }
}
