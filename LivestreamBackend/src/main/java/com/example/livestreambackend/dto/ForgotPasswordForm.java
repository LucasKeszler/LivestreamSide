package com.example.livestreambackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * The "Glemt adgangskode" form: only the e-mail.
 */
public class ForgotPasswordForm {

    @NotBlank(message = "E-mail skal udfyldes")
    @Email(message = "Ugyldig e-mail")
    private String email;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
