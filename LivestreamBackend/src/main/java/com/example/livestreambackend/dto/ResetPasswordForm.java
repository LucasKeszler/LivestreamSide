package com.example.livestreambackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The "Vælg ny adgangskode" form. The token comes from the link and is sent back in a hidden field.
 */
public class ResetPasswordForm {

    private String token;

    @NotBlank(message = "Adgangskode skal udfyldes")
    @Size(min = 8, max = 72, message = "Adgangskoden skal være mellem 8 og 72 tegn")
    private String password;

    @NotBlank(message = "Gentag adgangskoden")
    private String confirmPassword;

    public boolean passwordsMatch() {
        return password != null && password.equals(confirmPassword);
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
