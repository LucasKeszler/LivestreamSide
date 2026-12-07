package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.EmailVerificationService;
import com.example.livestreambackend.service.SpeakerAccountService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * "Min konto": name, e-mail, whether the e-mail is verified, and the linked speaker profile.
 * Requires login (not in permitAll). The e-mail always comes from the login, never from the URL or a form.
 */
@Controller
public class AccountController {

    private final SpeakerAccountService speakerAccountService;
    private final EmailVerificationService emailVerificationService;

    public AccountController(SpeakerAccountService speakerAccountService,
                             EmailVerificationService emailVerificationService) {
        this.speakerAccountService = speakerAccountService;
        this.emailVerificationService = emailVerificationService;
    }

    @GetMapping("/account")
    public String showAccount(Authentication authentication, Model model) {
        model.addAttribute("account", speakerAccountService.getAccountOverview(authentication.getName()));
        return "account";
    }

    /**
     * Sends a new "Bekræft din e-mail" link (older links stop working).
     */
    @PostMapping("/account/resend-verification")
    public String resendVerification(Authentication authentication) {
        emailVerificationService.resendVerification(authentication.getName());
        return "redirect:/account?sent";
    }
}
