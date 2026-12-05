package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.ForgotPasswordForm;
import com.example.livestreambackend.dto.ResetPasswordForm;
import com.example.livestreambackend.exception.InvalidResetTokenException;
import com.example.livestreambackend.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * "Glemt adgangskode": the customer asks for a link by e-mail and then chooses a new password (issue #8).
 * Both pages are public, because the customer cannot log in.
 */
@Controller
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/forgot-password")
    public String showForgotForm(Model model) {
        model.addAttribute("form", new ForgotPasswordForm());
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String requestReset(@Valid @ModelAttribute("form") ForgotPasswordForm form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "forgot-password";
        }
        passwordResetService.requestReset(form.getEmail());
        // Same answer whether the e-mail has an account or not
        return "redirect:/forgot-password?sent";
    }

    @GetMapping("/reset-password")
    public String showResetForm(@RequestParam(required = false) String token, Model model) {
        if (!passwordResetService.isTokenValid(token)) {
            return "reset-password-invalid";
        }
        ResetPasswordForm form = new ResetPasswordForm();
        form.setToken(token);
        model.addAttribute("form", form);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@Valid @ModelAttribute("form") ResetPasswordForm form, BindingResult bindingResult) {
        if (!form.passwordsMatch()) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Adgangskoderne er ikke ens");
        }
        if (bindingResult.hasErrors()) {
            return "reset-password";
        }
        try {
            passwordResetService.resetPassword(form.getToken(), form.getPassword());
        } catch (InvalidResetTokenException e) {
            return "reset-password-invalid";
        }
        return "redirect:/login?reset";
    }
}
