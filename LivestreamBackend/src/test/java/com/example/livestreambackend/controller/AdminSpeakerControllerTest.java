package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.MethodSecurityConfig;
import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.AdminSpeakerRow;
import com.example.livestreambackend.dto.SpeakerForm;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.SpeakerAlreadyExistsException;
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

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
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

    @BeforeEach
    void setUp() {
        when(speakerService.findAllForAdmin()).thenReturn(List.of(
                new AdminSpeakerRow(1L, "Anna Holm", 21, "Klimaforsker", 2),
                new AdminSpeakerRow(2L, "Jonas Berg", null, "", 0)));
    }

    private static RequestPostProcessor admin() {
        return user("admin@example.com").roles("ADMIN");
    }

    private static MockHttpServletRequestBuilder validPost() {
        return post("/admin/speakers").with(csrf())
                .param("name", "Anna Holm")
                .param("birthDate", "2005-06-15")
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
    void admin_seesTheFormAndTheSpeakers_withAge() throws Exception {
        mockMvc.perform(get("/admin/speakers").with(admin()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/speakers"))
                .andExpect(content().string(containsString("Opret taler")))
                .andExpect(content().string(containsString("type=\"date\"")))
                .andExpect(content().string(containsString("Anna Holm")))
                .andExpect(content().string(containsString("<td>21</td>")))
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

        verify(speakerService).createSpeaker(argThat(form -> form.getName().equals("Anna Holm")
                && form.getBirthDate().equals(LocalDate.of(2005, 6, 15))));
    }

    @Test
    void invalidForm_showsErrors_andCreatesNothing() throws Exception {
        mockMvc.perform(post("/admin/speakers").with(admin()).with(csrf())
                        .param("name", " ").param("birthDate", ""))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "name", "birthDate"))
                .andExpect(content().string(containsString("Navn skal udfyldes")))
                .andExpect(content().string(containsString("Fødselsdato skal udfyldes")));

        verify(speakerService, never()).createSpeaker(any());
    }

    @Test
    void birthDateInTheFuture_isRejected() throws Exception {
        mockMvc.perform(post("/admin/speakers").with(admin()).with(csrf())
                        .param("name", "Anna Holm").param("birthDate", LocalDate.now().plusDays(1).toString()))
                .andExpect(model().attributeHasFieldErrors("form", "birthDate"));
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
        form.setBirthDate(LocalDate.of(2005, 6, 15));
        when(speakerService.getEditForm(1L)).thenReturn(form);

        mockMvc.perform(get("/admin/speakers/1/edit").with(admin()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/speaker-edit"))
                .andExpect(content().string(containsString("value=\"Anna Holm\"")))
                .andExpect(content().string(containsString("value=\"2005-06-15\"")));

        mockMvc.perform(post("/admin/speakers/1/edit").with(admin()).with(csrf())
                        .param("name", "Anna Holm Jensen").param("birthDate", "2005-06-15"))
                .andExpect(redirectedUrl("/admin/speakers?updated"));
        verify(speakerService).updateSpeaker(eq(1L), argThat(f -> f.getName().equals("Anna Holm Jensen")));
    }

    @Test
    void edit_toAnotherSpeakersName_showsErrorAtTheName() throws Exception {
        doThrow(new SpeakerAlreadyExistsException("Der findes allerede en taler med det navn"))
                .when(speakerService).updateSpeaker(eq(1L), any());

        mockMvc.perform(post("/admin/speakers/1/edit").with(admin()).with(csrf())
                        .param("name", "Jonas Berg").param("birthDate", "2005-06-15"))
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
}
