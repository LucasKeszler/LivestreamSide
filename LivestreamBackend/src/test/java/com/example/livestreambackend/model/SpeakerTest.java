package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SpeakerTest {

    @Test
    void roleText_joinsTitleAndOrganisation_withoutExtraCommas() {
        assertThat(new Speaker("A", "Klimaforsker", "KU", null).getRoleText()).isEqualTo("Klimaforsker, KU");
        assertThat(new Speaker("A", null, " ", null).getRoleText()).isEmpty();
    }

    @Test
    void editDetails_changesTheProfile() {
        Speaker anna = new Speaker("Anna Holm", null, null, null, null);

        anna.editDetails("Anna Holm Jensen", "Professor", "AU", "Ny bio", "https://x/y.jpg");

        assertThat(anna.getName()).isEqualTo("Anna Holm Jensen");
        assertThat(anna.getRoleText()).isEqualTo("Professor, AU");
        assertThat(anna.getBio()).isEqualTo("Ny bio");
        assertThat(anna.getPhotoUrl()).isEqualTo("https://x/y.jpg");
    }
}
