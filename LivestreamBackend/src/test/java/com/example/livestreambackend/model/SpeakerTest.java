package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SpeakerTest {

    private static Speaker bornOn(LocalDate birthDate) {
        return new Speaker("Anna Holm", birthDate, null, null, null, null);
    }

    @Test
    void age_isWholeYears_andGoesUpOnTheBirthday() {
        Speaker anna = bornOn(LocalDate.of(2005, 6, 15));

        assertThat(anna.getAge(LocalDate.of(2026, 6, 14))).isEqualTo(20);
        assertThat(anna.getAge(LocalDate.of(2026, 6, 15))).isEqualTo(21);
    }

    @Test
    void age_isNull_withoutBirthDate() {
        assertThat(new Speaker("Anna Holm").getAge(LocalDate.of(2026, 1, 1))).isNull();
    }

    @Test
    void roleText_joinsTitleAndOrganisation_withoutExtraCommas() {
        assertThat(new Speaker("A", "Klimaforsker", "KU", null).getRoleText()).isEqualTo("Klimaforsker, KU");
        assertThat(new Speaker("A", null, " ", null).getRoleText()).isEmpty();
    }

    @Test
    void editDetails_changesTheProfile() {
        Speaker anna = bornOn(LocalDate.of(2005, 6, 15));

        anna.editDetails("Anna Holm Jensen", LocalDate.of(2004, 1, 1), "Professor", "AU", "Ny bio", "https://x/y.jpg");

        assertThat(anna.getName()).isEqualTo("Anna Holm Jensen");
        assertThat(anna.getBirthDate()).isEqualTo(LocalDate.of(2004, 1, 1));
        assertThat(anna.getRoleText()).isEqualTo("Professor, AU");
        assertThat(anna.getPhotoUrl()).isEqualTo("https://x/y.jpg");
    }
}
