package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.VideoForm;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.VideoReferenceAlreadyInUseException;
import com.example.livestreambackend.service.EventService;
import com.example.livestreambackend.service.VideoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Admin: see and add videos (user story #17).
 * @PreAuthorize applies to every method in the class, so only ADMIN has access. See MethodSecurityConfig.
 */
@Controller
@RequestMapping("/admin/videos")
@PreAuthorize("hasRole('ADMIN')")
public class AdminVideoController {

    private final VideoService videoService;
    private final EventService eventService;

    public AdminVideoController(VideoService videoService, EventService eventService) {
        this.videoService = videoService;
        this.eventService = eventService;
    }

    @GetMapping
    public String showVideos(Model model) {
        model.addAttribute("form", new VideoForm());
        addPageData(model);
        return "admin/videos";
    }

    @PostMapping
    public String createVideo(@Valid @ModelAttribute("form") VideoForm form,
                              BindingResult bindingResult,
                              Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                videoService.createVideo(form.getEventId(), form.getTitle(), form.getDescription(),
                        form.getDurationMinutes(), form.getPrice(), form.getThumbnailUrl(),
                        form.toSpeakerNameList(), form.getVideoReference());
                return "redirect:/admin/videos?created";
            } catch (NotFoundException e) {
                // The event was deleted (or the id was changed by hand) after the page was loaded.
                bindingResult.rejectValue("eventId", "notFound", e.getMessage());
            } catch (VideoReferenceAlreadyInUseException e) {
                bindingResult.rejectValue("videoReference", "duplicate", e.getMessage());
            }
        }
        // Show the page again with the errors, the event list and the existing videos.
        addPageData(model);
        return "admin/videos";
    }

    /** The dropdown with events and the list of existing videos. */
    private void addPageData(Model model) {
        model.addAttribute("events", eventService.findAllEvents());
        model.addAttribute("videos", videoService.findAllForAdmin());
    }
}
