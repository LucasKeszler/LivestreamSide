package com.example.livestreambackend.controller;

import com.example.livestreambackend.mail.FakeEmailSender;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

/**
 * Test mailbox: shows the mails {@link FakeEmailSender} has "sent" to the logged-in user,
 * so the receipt can be seen in the demo.
 * <p>
 * Public, because a new user cannot log in before the e-mail is verified, and the "Bekræft din e-mail" mail
 * is only here. A guest only sees the mails to the e-mail they registered with in this browser
 * (kept in the session by RegistrationController), never other people's mails.
 * <p>
 * Removed together with {@link FakeEmailSender} when a real mail service is connected.
 */
@Controller
public class TestMailboxController {

    private final FakeEmailSender fakeEmailSender;

    public TestMailboxController(FakeEmailSender fakeEmailSender) {
        this.fakeEmailSender = fakeEmailSender;
    }

    /**
     * Session key for the e-mail a guest has just registered with.
     */
    public static final String REGISTERED_EMAIL_SESSION_KEY = "testMailboxRegisteredEmail";

    @GetMapping("/test-mailbox")
    public String showMailbox(Principal principal, HttpSession session, Model model) {
        String email = principal != null
                ? principal.getName()
                : (String) session.getAttribute(REGISTERED_EMAIL_SESSION_KEY);
        model.addAttribute("email", email);
        model.addAttribute("emails", email == null ? List.of() : fakeEmailSender.findSentTo(email));
        return "test-mailbox";
    }
}
