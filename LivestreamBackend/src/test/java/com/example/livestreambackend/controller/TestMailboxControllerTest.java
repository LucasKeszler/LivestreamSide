package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.mail.FakeEmailSender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TestMailboxController.class)
@Import({SecurityConfig.class, FakeEmailSender.class})
class TestMailboxControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FakeEmailSender fakeEmailSender;

    @Test
    void showsOnlyTheLoggedInUsersMails() throws Exception {
        fakeEmailSender.send("mads@example.com", "Kvittering til Mads", "Tak for dit køb");
        fakeEmailSender.send("lucas@example.com", "Kvittering til Lucas", "Tak for dit køb");

        mockMvc.perform(get("/test-mailbox").with(user("mads@example.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("test-mailbox"))
                .andExpect(content().string(containsString("Kvittering til Mads")))
                .andExpect(content().string(not(containsString("Kvittering til Lucas"))));
    }

    @Test
    void guest_isSentToLogin() throws Exception {
        mockMvc.perform(get("/test-mailbox"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
