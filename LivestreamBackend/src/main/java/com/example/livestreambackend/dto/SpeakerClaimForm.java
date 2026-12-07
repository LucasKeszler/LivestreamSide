package com.example.livestreambackend.dto;

import jakarta.validation.constraints.Size;

/**
 * The "Gør krav på profilen" form: an optional message to the admin.
 */
public class SpeakerClaimForm {

    @Size(max = 500, message = "Beskeden må højst være 500 tegn")
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
