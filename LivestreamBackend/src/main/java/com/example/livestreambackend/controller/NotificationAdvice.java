package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.CommentService;
import com.example.livestreambackend.service.NotificationService;
import com.example.livestreambackend.service.SpeakerAccountService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds "unreadNotificationCount" to the model of every page, so the header can show a red dot with the number
 * on the profile icon and on "Notifikationer". One count query per page for a logged-in user; 0 for guests.
 * For the admin it also adds "pendingClaimCount": "Gør krav på profilen" requests that wait for a decision,
 * shown as a red dot on "Anmodninger" (and counted in the dot on the profile icon), and "reportedCommentCount":
 * reported comments that wait for the admin, shown on "Rapporteringer".
 * <p>
 * The service is fetched through an ObjectProvider: @WebMvcTest tests do not load services, and then the count is 0,
 * so every controller test does not need a mock of NotificationService.
 */
@ControllerAdvice
public class NotificationAdvice {

    private final ObjectProvider<NotificationService> notificationService;
    private final ObjectProvider<SpeakerAccountService> speakerAccountService;
    private final ObjectProvider<CommentService> commentService;

    public NotificationAdvice(ObjectProvider<NotificationService> notificationService,
                              ObjectProvider<SpeakerAccountService> speakerAccountService,
                              ObjectProvider<CommentService> commentService) {
        this.notificationService = notificationService;
        this.speakerAccountService = speakerAccountService;
        this.commentService = commentService;
    }

    @ModelAttribute("unreadNotificationCount")
    public long unreadNotificationCount(Authentication authentication) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return 0;
        }
        NotificationService service = notificationService.getIfAvailable();
        return service == null ? 0 : service.countUnread(authentication.getName());
    }

    @ModelAttribute("pendingClaimCount")
    public long pendingClaimCount(Authentication authentication) {
        if (!isAdmin(authentication)) {
            return 0;
        }
        SpeakerAccountService service = speakerAccountService.getIfAvailable();
        return service == null ? 0 : service.countPendingClaims();
    }

    @ModelAttribute("reportedCommentCount")
    public long reportedCommentCount(Authentication authentication) {
        if (!isAdmin(authentication)) {
            return 0;
        }
        CommentService service = commentService.getIfAvailable();
        return service == null ? 0 : service.countReportedComments();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
