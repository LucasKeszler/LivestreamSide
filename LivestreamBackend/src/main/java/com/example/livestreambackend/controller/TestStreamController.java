package com.example.livestreambackend.controller;

import com.example.livestreambackend.streaming.PlaybackUrlSigner;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;

/**
 * Test player that plays the part of the video hosting service, used together with
 * FakeVideoProvider until a real service is chosen (like the test payment page for payments).
 * <p>
 * It does what the real service will do with a signed link: it only "plays" the video
 * when the token is valid and the link has not expired. Otherwise it answers 403.
 * Remove this class together with FakeVideoProvider when a real hosting service is connected.
 */
@Controller
public class TestStreamController {

    private final PlaybackUrlSigner signer;

    public TestStreamController(PlaybackUrlSigner signer) {
        this.signer = signer;
    }

    @GetMapping("/test-stream/{reference}")
    public String stream(@PathVariable String reference,
                         @RequestParam(required = false) Long expires,
                         @RequestParam(required = false) String token,
                         HttpServletResponse response,
                         Model model) {
        if (expires == null || !signer.isValid(reference, expires, token)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return "test-stream-denied";
        }

        model.addAttribute("reference", reference);
        model.addAttribute("expiresAt", Instant.ofEpochSecond(expires));
        return "test-stream";
    }
}
