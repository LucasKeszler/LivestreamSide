package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.VideoForm;
import com.example.livestreambackend.config.MethodSecurityConfig;
import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.AdminVideoRow;
import com.example.livestreambackend.dto.SpeakerOption;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.VideoReferenceAlreadyInUseException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.service.EventService;
import com.example.livestreambackend.service.SpeakerService;
import com.example.livestreambackend.service.VideoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminVideoController.class)
@Import({SecurityConfig.class, MethodSecurityConfig.class})
class AdminVideoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VideoService videoService;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private SpeakerService speakerService;

    @BeforeEach
    void setUp() {
        when(eventService.findAllEvents())
                .thenReturn(List.of(new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026)));
        when(videoService.findAllForAdmin())
                .thenReturn(List.of(new AdminVideoRow(1L, "Klimadebat", 2026, "Folkemødet 2026",
                        List.of(new SpeakerRef(1L, "Mette Hansen")), new BigDecimal("49.00"), false, false)));
        // The speaker profiles that can be chosen in the search field
        when(speakerService.findAllOptions()).thenReturn(List.of(
                new SpeakerOption(1L, "Mette Hansen", 45, "Journalist, DR"),
                new SpeakerOption(2L, "Lars Jensen", null, "")));
    }

    // --- Access ---

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/videos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void normalUser_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/videos").with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void normalUser_cannotCreateVideo() throws Exception {
        mockMvc.perform(validPost().with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());

        verify(videoService, never()).createVideo(any(), any(), any(), any(), any(), any(), any(), any());
    }

    // --- Admin ---

    @Test
    void admin_seesFormEventsAndExistingVideos() throws Exception {
        mockMvc.perform(get("/admin/videos").with(admin()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/videos"))
                .andExpect(model().attributeExists("form", "events", "videos"))
                .andExpect(content().string(containsString("Folkemødet 2026")))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(containsString("49,00 kr.")))
                .andExpect(content().string(containsString("Mangler videofil")));
    }

    @Test
    void admin_createsVideoAndIsRedirected() throws Exception {
        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/videos?created"));

        verify(videoService).createVideo(1L, "Klimadebat", "Debat om klima", 60,
                new BigDecimal("49.00"), "", List.of(1L, 2L), "abc-123");
    }

    @Test
    void admin_invalidForm_showsErrors() throws Exception {
        mockMvc.perform(post("/admin/videos").with(admin()).with(csrf())
                        .param("eventId", "")
                        .param("title", "")
                        .param("price", "0")
                        .param("durationMinutes", "0")
                        .param("speakerIds", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/videos"))
                .andExpect(model().attributeHasFieldErrors("form", "eventId", "title", "price", "durationMinutes", "speakerIds"));

        verify(videoService, never()).createVideo(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void admin_unknownEvent_showsErrorOnEvent() throws Exception {
        when(videoService.createVideo(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new NotFoundException("Eventet findes ikke"));

        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "eventId"))
                .andExpect(content().string(containsString("Eventet findes ikke")));
    }

    @Test
    void admin_duplicateReference_showsErrorOnReference() throws Exception {
        when(videoService.createVideo(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new VideoReferenceAlreadyInUseException("Video-referencen bruges allerede af en anden video"));

        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "videoReference"))
                .andExpect(content().string(containsString("Video-referencen bruges allerede")));
    }

    private static MockHttpServletRequestBuilder validPost() {
        return post("/admin/videos").with(csrf())
                .param("eventId", "1")
                .param("title", "Klimadebat")
                .param("description", "Debat om klima")
                .param("durationMinutes", "60")
                .param("price", "49.00")
                .param("thumbnailUrl", "")
                .param("speakerIds", "1", "2")
                .param("videoReference", "abc-123");
    }

    private static RequestPostProcessor admin() {
        return user("admin@example.com").roles("ADMIN");
    }

    // --- Edit and hide (user story #18) ---

    private void editPageData() {
        VideoForm form = new VideoForm();
        form.setEventId(1L);
        form.setTitle("Klimadebat");
        form.setSpeakerIds(List.of(1L));
        form.setPrice(new BigDecimal("49.00"));
        when(videoService.getEditForm(1L)).thenReturn(form);
        when(videoService.getAdminRow(1L)).thenReturn(new AdminVideoRow(1L, "Klimadebat", 2026, "Folkemødet 2026",
                List.of(new SpeakerRef(1L, "Mette Hansen")), new BigDecimal("49.00"), true, false));
    }

    private static MockHttpServletRequestBuilder validEditPost() {
        return post("/admin/videos/1/edit").with(csrf())
                .param("eventId", "1")
                .param("title", "Klimadebat (rettet)")
                .param("speakerIds", "1", "2")
                .param("price", "59.00")
                .param("videoReference", "ref-1");
    }

    @Test
    void list_titleLinksToTheVideoPage() throws Exception {
        mockMvc.perform(get("/admin/videos").with(admin()))
                .andExpect(content().string(containsString("<a href=\"/videos/1\">&quot;Klimadebat&quot;</a>")));
    }

    @Test
    void list_speakerNamesLinkToTheirProfiles() throws Exception {
        mockMvc.perform(get("/admin/videos").with(admin()))
                .andExpect(content().string(containsString("class=\"speaker-link\" href=\"/speakers/1\">Mette Hansen</a>")));
    }

    @Test
    void list_hasEditButton_andHideIsOnlyOnTheEditPage() throws Exception {
        mockMvc.perform(get("/admin/videos").with(admin()))
                .andExpect(content().string(containsString("/admin/videos/1/edit")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("/admin/videos/1/hide"))));
    }

    @Test
    void hiddenVideo_isMarkedInTheList() throws Exception {
        when(videoService.findAllForAdmin()).thenReturn(List.of(new AdminVideoRow(1L, "Klimadebat", 2026,
                "Folkemødet 2026", List.of(new SpeakerRef(1L, "Mette Hansen")), new BigDecimal("49.00"), true, true)));

        mockMvc.perform(get("/admin/videos").with(admin()))
                .andExpect(content().string(containsString("Skjult")));
    }

    @Test
    void editPage_hasRedHideButton_nextToSave() throws Exception {
        editPageData();

        mockMvc.perform(get("/admin/videos/1/edit").with(admin()))
                .andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder(
                        "Gem ændringer", "Annullér", "class=\"button-danger\"", "/admin/videos/1/hide", "Skjul video")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Vis video"))));
    }

    @Test
    void editPage_ofHiddenVideo_hasGreenShowButton() throws Exception {
        editPageData();
        when(videoService.getAdminRow(1L)).thenReturn(new AdminVideoRow(1L, "Klimadebat", 2026, "Folkemødet 2026",
                List.of(new SpeakerRef(1L, "Mette Hansen")), new BigDecimal("49.00"), true, true));

        mockMvc.perform(get("/admin/videos/1/edit").with(admin()))
                .andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder(
                        "class=\"button-success\"", "/admin/videos/1/show", "Vis video")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Skjul video"))));
    }

    @Test
    void editPage_showsTheCurrentValues() throws Exception {
        editPageData();

        mockMvc.perform(get("/admin/videos/1/edit").with(admin()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/video-edit"))
                .andExpect(content().string(containsString("value=\"Klimadebat\"")))
                .andExpect(content().string(containsString("Folkemødet 2026")));
    }

    @Test
    void edit_savesAndRedirects() throws Exception {
        mockMvc.perform(validEditPost().with(admin()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/videos?updated"));

        verify(videoService).updateVideo(eq(1L), eq("Klimadebat (rettet)"), any(), any(),
                eq(new BigDecimal("59.00")), any(), eq(List.of(1L, 2L)), eq("ref-1"));
    }

    @Test
    void edit_withInvalidData_showsErrorsAndSavesNothing() throws Exception {
        editPageData();

        mockMvc.perform(post("/admin/videos/1/edit").with(admin()).with(csrf())
                        .param("eventId", "1").param("title", "").param("speakerIds", "1").param("price", "49"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/video-edit"))
                .andExpect(content().string(containsString("Titel skal udfyldes")));

        verify(videoService, never()).updateVideo(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void edit_withReferenceUsedByAnotherVideo_showsErrorAtTheField() throws Exception {
        editPageData();
        doThrow(new VideoReferenceAlreadyInUseException("Video-referencen bruges allerede af en anden video"))
                .when(videoService).updateVideo(any(), any(), any(), any(), any(), any(), any(), any());

        mockMvc.perform(validEditPost().with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Video-referencen bruges allerede")));
    }

    @Test
    void unknownVideo_editPageGives404() throws Exception {
        when(videoService.getEditForm(99L)).thenThrow(new NotFoundException("Videoen findes ikke"));

        mockMvc.perform(get("/admin/videos/99/edit").with(admin()))
                .andExpect(status().isNotFound());
    }

    @Test
    void hideAndShow_changeVisibility() throws Exception {
        mockMvc.perform(post("/admin/videos/1/hide").with(admin()).with(csrf()))
                .andExpect(redirectedUrl("/admin/videos?hidden"));
        verify(videoService).setHidden(1L, true);

        mockMvc.perform(post("/admin/videos/1/show").with(admin()).with(csrf()))
                .andExpect(redirectedUrl("/admin/videos?shown"));
        verify(videoService).setHidden(1L, false);
    }

    @Test
    void normalUser_cannotEditOrHide() throws Exception {
        mockMvc.perform(validEditPost().with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/videos/1/hide").with(user("kunde@example.com").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());

        verify(videoService, never()).updateVideo(any(), any(), any(), any(), any(), any(), any(), any());
        verify(videoService, never()).setHidden(any(), anyBoolean());
    }

    // --- Choosing speaker profiles in a search field ---

    @Test
    void form_hasTheSpeakerSearchField_withEveryProfile_andNoNameTextField() throws Exception {
        mockMvc.perform(get("/admin/videos").with(admin()))
                .andExpect(model().attributeExists("speakerOptions"))
                .andExpect(content().string(containsString("id=\"speaker-search\"")))
                .andExpect(content().string(containsString("data-label=\"Mette Hansen, 45\"")))
                .andExpect(content().string(containsString("data-label=\"Lars Jensen\"")))
                .andExpect(content().string(containsString("/js/speaker-picker.js")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("name=\"speakerNames\""))));
    }

    @Test
    void editPage_showsTheChosenSpeakersAsChips() throws Exception {
        editPageData();

        String html = mockMvc.perform(get("/admin/videos/1/edit").with(admin()))
                .andReturn().getResponse().getContentAsString();

        // Mette (id 1) is chosen: a chip with a hidden input; Lars is only in the search list
        org.assertj.core.api.Assertions.assertThat(html)
                .contains("class=\"speaker-chip\"")
                .contains("<input type=\"hidden\" name=\"speakerIds\" value=\"1\">")
                .doesNotContain("<input type=\"hidden\" name=\"speakerIds\" value=\"2\">");
    }

    @Test
    void noSpeakerChosen_showsErrorAtTheSpeakers() throws Exception {
        mockMvc.perform(post("/admin/videos").with(admin()).with(csrf())
                        .param("eventId", "1").param("title", "Klimadebat").param("price", "49.00"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "speakerIds"))
                .andExpect(content().string(containsString("Vælg mindst én taler")));
    }

    @Test
    void unknownSpeaker_showsErrorAtTheSpeakers() throws Exception {
        when(videoService.createVideo(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new IllegalArgumentException("En af de valgte talere findes ikke længere"));

        mockMvc.perform(validPost().with(admin()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "speakerIds"))
                .andExpect(content().string(containsString("findes ikke længere")));
    }

    @Test
    void withoutProfiles_theFormLinksToCreateASpeaker() throws Exception {
        when(speakerService.findAllOptions()).thenReturn(List.of());

        mockMvc.perform(get("/admin/videos").with(admin()))
                .andExpect(content().string(containsString("Der er ingen talerprofiler endnu.")))
                .andExpect(content().string(containsString("href=\"/admin/speakers\"")));
    }
}
