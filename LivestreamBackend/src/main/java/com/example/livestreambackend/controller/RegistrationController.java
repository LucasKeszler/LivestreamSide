package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.RegistrationForm;
import com.example.livestreambackend.exception.EmailAlreadyInUseException;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.service.AccountService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final AccountService accountService;

    public RegistrationController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public String showForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "register";
    }

    @PostMapping
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult bindingResult,
                           RedirectAttributes redirectAttributes, HttpSession session) {
        if (!form.passwordsMatch()) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Adgangskoderne er ikke ens");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            accountService.register(form.getName(), form.getEmail(), form.getPassword());
        } catch (EmailAlreadyInUseException e) {
            bindingResult.rejectValue("email", "duplicate", "Der findes allerede en konto med denne e-mail");
            return "register";
        }

        // The user cannot log in before the e-mail is verified, so show "Tjek din indbakke".
        // A flash attribute keeps the e-mail out of the URL.
        String email = Account.normalizeEmail(form.getEmail());
        redirectAttributes.addFlashAttribute("email", email);
        // Test version only: lets the guest open the test mailbox and find the link (removed with FakeEmailSender)
        session.setAttribute(TestMailboxController.REGISTERED_EMAIL_SESSION_KEY, email);
        return "redirect:/register/check-email";
    }

    /**
     * "Tjek din indbakke" after registering, with a button that sends the link again.
     */
    @GetMapping("/check-email")
    public String checkEmail() {
        return "check-email";
    }
}
