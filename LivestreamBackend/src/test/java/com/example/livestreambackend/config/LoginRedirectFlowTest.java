package com.example.livestreambackend.config;

import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

/**
 * "Log ind for at købe" links straight to the checkout page. A guest is sent to the login page first,
 * and after logging in Spring Security brings them back to the checkout page they tried to open.
 */
@SpringBootTest
@AutoConfigureMockMvc
class LoginRedirectFlowTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Only accounts with a verified e-mail can log in.
     */
    private static Account verified(Account account) {
        account.markEmailVerified(java.time.LocalDateTime.now());
        return account;
    }

    private MockHttpSession loginAfterOpening(String checkoutUrl, String email) throws Exception {
        accountRepository.save(verified(new Account(email, "Gæst", passwordEncoder.encode("kode12345"), Role.USER)));
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get(checkoutUrl).session(session))
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/login").session(session).with(csrf())
                        .param("email", email)
                        .param("password", "kode12345"))
                .andExpect(redirectedUrl("http://localhost" + checkoutUrl + "?continue"));
        return session;
    }

    @Test
    void guestWhoClicksBuyVideo_landsOnTheVideoCheckoutAfterLogin() throws Exception {
        loginAfterOpening("/checkout/video/1", "login-video@example.com");
    }

    @Test
    void guestWhoClicksBuyYearPass_landsOnTheYearPassCheckoutAfterLogin() throws Exception {
        loginAfterOpening("/checkout/year-pass/1", "login-pass@example.com");
    }

    @Test
    void normalLogin_stillGoesToTheFrontPage() throws Exception {
        accountRepository.save(verified(new Account("login-plain@example.com", "Gæst", passwordEncoder.encode("kode12345"), Role.USER)));

        mockMvc.perform(post("/login").with(csrf())
                        .param("email", "login-plain@example.com")
                        .param("password", "kode12345"))
                .andExpect(redirectedUrl("/"));
    }
}
