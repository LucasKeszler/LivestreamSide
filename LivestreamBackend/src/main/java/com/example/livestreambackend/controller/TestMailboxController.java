package com.example.livestreambackend.controller;

import com.example.livestreambackend.mail.FakeEmailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

/**
 * Test mailbox: shows the mails {@link FakeEmailSender} has "sent" to the logged-in user,
 * so the receipt can be seen in the demo.
 * <p>
 * Removed together with {@link FakeEmailSender} when a real mail service is connected.
 */
@Controller
public class TestMailboxController {

    private final FakeEmailSender fakeEmailSender;

    public TestMailboxController(FakeEmailSender fakeEmailSender) {
        this.fakeEmailSender = fakeEmailSender;
    }

    @GetMapping("/test-mailbox")
    public String showMailbox(Principal principal, Model model) {
        model.addAttribute("emails", fakeEmailSender.findSentTo(principal.getName()));
        return "test-mailbox";
    }
}
