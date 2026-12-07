package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * "Notifikationer" in the profile menu. Requires login (not in permitAll); the e-mail comes from the login.
 * Opening the page marks the notifications as read, so the red dot disappears.
 */
@Controller
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/notifications")
    public String showNotifications(Authentication authentication, Model model) {
        model.addAttribute("notifications", notificationService.openNotifications(authentication.getName()));
        // The page itself has just marked them as read, so the header shows no dot
        model.addAttribute("unreadNotificationCount", 0L);
        return "notifications";
    }
}
