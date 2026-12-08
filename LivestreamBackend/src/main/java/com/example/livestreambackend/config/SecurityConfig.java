package com.example.livestreambackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;

import java.util.Map;

/**
 * Adgangsregler, login og logout.
 * <p>
 * Alt, der ikke står i listen over offentlige sider, kræver login.
 * Køb er derfor automatisk kun for indloggede brugere.
 * Når katalog- og videosider bygges, skal deres URL'er tilføjes til permitAll,
 * så gæster kan se dem.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/search", "/register", "/register/check-email", "/login", "/forgot-password", "/reset-password", "/verify-email", "/verify-email/resend", "/test-mailbox", "/error", "/terms", "/privacy",
                                "/css/**", "/js/**", "/images/**", "/videos/*", "/speakers", "/speakers/*").permitAll()
                        .anyRequest().authenticated())
                // The player on /videos/{id}/watch shows the video in an iframe from our own site.
                // Spring Security's default (DENY) would block it, so frames are allowed from the same site only.
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin()))
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        // Ved forkert login sendes brugeren til /login?error med en generel fejlbesked,
                        // og ved en ikke-bekræftet e-mail til /login?unverified (se loginFailureHandler).
                        .failureHandler(loginFailureHandler())
                        // Efter login: tilbage til den side, man prøvede at åbne, ellers forsiden.
                        .defaultSuccessUrl("/", false)
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        return http.build();
    }

    /**
     * Wrong e-mail or password → /login?error. An account whose e-mail is not verified yet
     * (the account is "disabled", see AccountUserDetails) → /login?unverified, where a new link can be requested.
     */
    private AuthenticationFailureHandler loginFailureHandler() {
        ExceptionMappingAuthenticationFailureHandler handler = new ExceptionMappingAuthenticationFailureHandler();
        handler.setDefaultFailureUrl("/login?error");
        handler.setExceptionMappings(Map.of(DisabledException.class.getName(), "/login?unverified"));
        return handler;
    }
}
