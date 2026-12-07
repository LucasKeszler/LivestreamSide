package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.streaming.PlaybackUrlSigner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Uses the real signer, so the whole "signed and time-limited" check is tested through HTTP.
 */
@WebMvcTest(TestStreamController.class)
@Import({SecurityConfig.class, PlaybackUrlSigner.class})
class TestStreamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaybackUrlSigner signer;

    @Test
    void validLink_playsTheVideo() throws Exception {
        long expires = signer.newExpiry();

        mockMvc.perform(get("/test-stream/ref-1").with(user("mads@example.com"))
                        .param("expires", String.valueOf(expires))
                        .param("token", signer.sign("ref-1", expires)))
                .andExpect(status().isOk())
                .andExpect(view().name("test-stream"))
                .andExpect(content().string(containsString("ref-1")));
    }

    @Test
    void validLink_mayBeShownInAFrameOnOurOwnSite() throws Exception {
        long expires = signer.newExpiry();

        // The watch page embeds the player in an iframe; DENY would make it a black box.
        mockMvc.perform(get("/test-stream/ref-1").with(user("mads@example.com"))
                        .param("expires", String.valueOf(expires))
                        .param("token", signer.sign("ref-1", expires)))
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"));
    }

    @Test
    void tamperedLink_isForbidden() throws Exception {
        long expires = signer.newExpiry();

        mockMvc.perform(get("/test-stream/ref-2").with(user("mads@example.com"))
                        .param("expires", String.valueOf(expires))
                        .param("token", signer.sign("ref-1", expires)))
                .andExpect(status().isForbidden())
                .andExpect(view().name("test-stream-denied"));
    }

    @Test
    void expiredLink_isForbidden() throws Exception {
        long expired = 1_000L; // 1970

        mockMvc.perform(get("/test-stream/ref-1").with(user("mads@example.com"))
                        .param("expires", String.valueOf(expired))
                        .param("token", signer.sign("ref-1", expired)))
                .andExpect(status().isForbidden());
    }

    @Test
    void linkWithoutToken_isForbidden() throws Exception {
        mockMvc.perform(get("/test-stream/ref-1").with(user("mads@example.com")))
                .andExpect(status().isForbidden());
    }
}
