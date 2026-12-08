package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.MethodSecurityConfig;
import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.AdminSpeakerRow;
import com.example.livestreambackend.dto.SpeakerForm;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.SpeakerAlreadyExistsException;
import com.example.livestreambackend.exception.SpeakerEmailInUseException;
import com.example.livestreambackend.service.SpeakerAccountService;
import com.example.livestreambackend.service.SpeakerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminSpeakerController.class)
@Import({SecurityConfig.class, MethodSecurityConfig.class})
class AdminSpeakerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpeakerService speakerService;

    @MockitoBean
    private SpeakerAccountService speakerAccountService;

    @BeforeEach
    void setUp() {
        when(speakerService.findAllForAdmin()).thenReturn(List.of(
                new AdminSpeakerRow(1L, "Anna Holm", "Klimaforsker", 2),
                new AdminSpeakerRow(2L, "Jonas Berg", "", 0)));
    }

    private static RequestPostProcessor admin() {
        return user("admin@example.com").roles("ADMIN");
    }

    private static MockHttpServletRequestBuilder validPost() {
        return post("/admin/speakers").with(csrf())
                .param("name", "Anna Holm")
                .param("title", "Klimaforsker");
    }

    @Test
    void guest_isRedirectedToLogin_andUserIsForbidden() throws Exception {
        mockMvc.perform(get("/admin/speakers"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/admin/speakers").with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(validPost().with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());

        verify(speakerService, never()).createSpeaker(any());
    }

    @Test
    void admin_seesTheFormAndTheSpeakers_withoutAge() throws Exception {
        mockMvc.perform(get("/admin/speakers").with(admin()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/speakers"))
                .andExpect(content().string(containsString("Opret taler")))
                .andExpect(content().string(containsString("Anna Holm")))
                // No birth date to fill in and no age column
                .andExpect(content().string(not(containsString("Fødselsdato"))))
                .andExpect(content().string(not(containsString("type=\"date\""))))
                .andExpect(content().string(not(containsString("<th>Alder</th>"))))
                .andExpect(content().string(containsString("/admin/speakers/1/edit")));
    }

    @Test
    void list_speakerNameLinksToTheProfile() throws Exception {
        mockMvc.perform(get("/admin/speakers").with(admin()))
                .andExpect(content().string(containsString("class=\"admin-speaker-link\" href=\"/speakers/1\"")));
    }

    @Test
    void admin_createsSpeaker_andIsRedirected() throws Exception {
        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/speakers?created"));

        verify(speakerService).createSpeaker(argThat(form -> form.getName().equals("Anna Holm")));
    }

    @Test
    void invalidForm_showsErrors_andCreatesNothing() throws Exception {
        mockMvc.perform(post("/admin/speakers").with(admin()).with(csrf())
                        .param("name", " "))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "name"))
                .andExpect(content().string(containsString("Navn skal udfyldes")));

        verify(speakerService, never()).createSpeaker(any());
    }

    @Test
    void duplicateName_showsErrorAtTheName() throws Exception {
        when(speakerService.createSpeaker(any()))
                .thenThrow(new SpeakerAlreadyExistsException("Der findes allerede en taler med det navn"));

        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "name"))
                .andExpect(content().string(containsString("Der findes allerede en taler med det navn")));
    }

    @Test
    void editPage_showsTheCurrentValues_andSaves() throws Exception {
        SpeakerForm form = new SpeakerForm();
        form.setName("Anna Holm");
        when(speakerService.getEditForm(1L)).thenReturn(form);

        mockMvc.perform(get("/admin/speakers/1/edit").with(admin()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/speaker-edit"))
                .andExpect(content().string(containsString("value=\"Anna Holm\"")));

        mockMvc.perform(post("/admin/speakers/1/edit").with(admin()).with(csrf())
                        .param("name", "Anna Holm Jensen"))
                .andExpect(redirectedUrl("/admin/speakers?updated"));
        verify(speakerService).updateSpeaker(eq(1L), argThat(f -> f.getName().equals("Anna Holm Jensen")));
    }

    @Test
    void edit_toAnotherSpeakersName_showsErrorAtTheName() throws Exception {
        doThrow(new SpeakerAlreadyExistsException("Der findes allerede en taler med det navn"))
                .when(speakerService).updateSpeaker(eq(1L), any());

        mockMvc.perform(post("/admin/speakers/1/edit").with(admin()).with(csrf())
                        .param("name", "Jonas Berg"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/speaker-edit"))
                .andExpect(content().string(containsString("Der findes allerede en taler med det navn")));
    }

    @Test
    void unknownSpeaker_editPageGives404() throws Exception {
        when(speakerService.getEditForm(99L)).thenThrow(new NotFoundException("Taleren findes ikke"));

        mockMvc.perform(get("/admin/speakers/99/edit").with(admin()))
                .andExpect(status().isNotFound());
    }

    // ---------- Speaker e-mail and linked account (user story B) ----------

    @Test
    void emailUsedByAnotherSpeaker_showsErrorAtTheEmail() throws Exception {
        doThrow(new SpeakerEmailInUseException("En anden taler har allerede denne e-mail"))
                .when(speakerService).updateSpeaker(eq(1L), any());

        mockMvc.perform(post("/admin/speakers/1/edit").with(admin()).with(csrf())
                        .param("name", "Anna Holm").param("email", "jonas@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/speaker-edit"))
                .andExpect(model().attributeHasFieldErrors("form", "email"))
                .andExpect(content().string(containsString("En anden taler har allerede denne e-mail")));
    }

    @Test
    void editPage_showsTheLinkedAccount_andAnUnlinkButton() throws Exception {
        SpeakerForm form = new SpeakerForm();
        form.setName("Anna Holm");
        when(speakerService.getEditForm(1L)).thenReturn(form);
        when(speakerService.getLinkedAccountEmail(1L)).thenReturn("anna@example.com");

        mockMvc.perform(get("/admin/speakers/1/edit").with(admin()))
                .andExpect(content().string(containsString("anna@example.com")))
                .andExpect(content().string(containsString("action=\"/admin/speakers/1/unlink\"")));
    }

    @Test
    void unlink_removesTheLink_andReturnsToTheEditPage() throws Exception {
        mockMvc.perform(post("/admin/speakers/1/unlink").with(admin()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/speakers/1/edit?unlinked"));

        verify(speakerAccountService).unlinkSpeaker(1L);
    }

    @Test
    void unlink_isOnlyForAdmin() throws Exception {
        mockMvc.perform(post("/admin/speakers/1/unlink").with(user("kunde@example.com").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(speakerAccountService);
    }
}
