package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.EmailVerificationService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * The link in the "Bekræft din e-mail" mail (user story A). Public (in permitAll), because the user
 * cannot log in before the e-mail is verified (AccountUserDetails is disabled until then).
 * Verifying the e-mail also links the account to a speaker profile with the same e-mail (user story B).
 */
@Controller
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;

    public EmailVerificationController(EmailVerificationService emailVerificationService) {
        this.emailVerificationService = emailVerificationService;
    }

    @GetMapping("/verify-email")
    public String verify(@RequestParam(required = false) String token) {
        return emailVerificationService.verify(token) ? "email-verified" : "email-verification-invalid";
    }

    /**
     * "Få et nyt link" – used from the login page and from "Tjek din indbakke". Public, because the user
     * cannot log in before the e-mail is verified.
     */
    @GetMapping("/verify-email/resend")
    public String showResendForm() {
        return "verify-email-resend";
    }

    /**
     * Always answers the same, whether an account has the e-mail or not (no reveal of accounts).
     */
    @PostMapping("/verify-email/resend")
    public String resend(@RequestParam(required = false) String email) {
        emailVerificationService.resendVerification(email);
        return "redirect:/verify-email/resend?sent";
    }
}
