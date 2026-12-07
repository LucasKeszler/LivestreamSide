package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.mail.FakeEmailSender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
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
    void guestWithoutRegistration_seesNoMails() throws Exception {
        fakeEmailSender.send("lucas@example.com", "Kvittering til Lucas", "Tak for dit køb");

        mockMvc.perform(get("/test-mailbox"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Log ind for at se dine mails")))
                .andExpect(content().string(not(containsString("Kvittering til Lucas"))));
    }

    @Test
    void guestWhoJustRegistered_seesOnlyTheMailsToThatEmail() throws Exception {
        fakeEmailSender.send("ny@example.com", "Bekræft din e-mail", "Klik på linket");
        fakeEmailSender.send("lucas@example.com", "Kvittering til Lucas", "Tak for dit køb");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(TestMailboxController.REGISTERED_EMAIL_SESSION_KEY, "ny@example.com");

        mockMvc.perform(get("/test-mailbox").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bekræft din e-mail")))
                .andExpect(content().string(not(containsString("Kvittering til Lucas"))));
    }
}
