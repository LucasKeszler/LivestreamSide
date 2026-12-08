package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.VideoForm;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.VideoReferenceAlreadyInUseException;
import com.example.livestreambackend.service.EventService;
import com.example.livestreambackend.service.SpeakerService;
import com.example.livestreambackend.service.VideoService;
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
 * Admin: see, add, edit and hide videos (user stories #17 and #18).
 *
 * @PreAuthorize applies to every method in the class, so only ADMIN has access. See MethodSecurityConfig.
 */
@Controller
@RequestMapping("/admin/videos")
@PreAuthorize("hasRole('ADMIN')")
public class AdminVideoController {

    private final VideoService videoService;
    private final EventService eventService;
    private final SpeakerService speakerService;

    public AdminVideoController(VideoService videoService, EventService eventService, SpeakerService speakerService) {
        this.videoService = videoService;
        this.eventService = eventService;
        this.speakerService = speakerService;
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
                        form.getSpeakerIds(), form.getVideoReference());
                return "redirect:/admin/videos?created";
            } catch (NotFoundException e) {
                // The event was deleted (or the id was changed by hand) after the page was loaded.
                bindingResult.rejectValue("eventId", "notFound", e.getMessage());
            } catch (IllegalArgumentException e) {
                bindingResult.rejectValue("speakerIds", "invalid", e.getMessage());
            } catch (VideoReferenceAlreadyInUseException e) {
                bindingResult.rejectValue("videoReference", "duplicate", e.getMessage());
            }
        }
        // Show the page again with the errors, the event list and the existing videos.
        addPageData(model);
        return "admin/videos";
    }

    /**
     * The edit page for one video (user story #18).
     */
    @GetMapping("/{videoId}/edit")
    public String showEditForm(@PathVariable Long videoId, Model model) {
        model.addAttribute("form", videoService.getEditForm(videoId));
        model.addAttribute("video", videoService.getAdminRow(videoId));
        model.addAttribute("speakerOptions", speakerService.findAllOptions());
        return "admin/video-edit";
    }

    @PostMapping("/{videoId}/edit")
    public String updateVideo(@PathVariable Long videoId,
                              @Valid @ModelAttribute("form") VideoForm form,
                              BindingResult bindingResult,
                              Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                videoService.updateVideo(videoId, form.getTitle(), form.getDescription(),
                        form.getDurationMinutes(), form.getPrice(), form.getThumbnailUrl(),
                        form.getSpeakerIds(), form.getVideoReference());
                return "redirect:/admin/videos?updated";
            } catch (VideoReferenceAlreadyInUseException e) {
                bindingResult.rejectValue("videoReference", "duplicate", e.getMessage());
            } catch (IllegalArgumentException e) {
                bindingResult.rejectValue("speakerIds", "invalid", e.getMessage());
            }
        }
        model.addAttribute("video", videoService.getAdminRow(videoId));
        model.addAttribute("speakerOptions", speakerService.findAllOptions());
        return "admin/video-edit";
    }

    /**
     * Hides the video from the catalogue and search. Customers with access can still watch it.
     */
    @PostMapping("/{videoId}/hide")
    public String hideVideo(@PathVariable Long videoId) {
        videoService.setHidden(videoId, true);
        return "redirect:/admin/videos?hidden";
    }

    @PostMapping("/{videoId}/show")
    public String showVideo(@PathVariable Long videoId) {
        videoService.setHidden(videoId, false);
        return "redirect:/admin/videos?shown";
    }

    /**
     * The dropdown with events, the speaker profiles for the search field and the list of existing videos.
     */
    private void addPageData(Model model) {
        model.addAttribute("events", eventService.findAllEvents());
        model.addAttribute("speakerOptions", speakerService.findAllOptions());
        model.addAttribute("videos", videoService.findAllForAdmin());
    }
}
