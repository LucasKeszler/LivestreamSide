package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * E-mail verification and the link to a speaker profile on Account (user stories A and B).
 */
class AccountSpeakerLinkTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 7, 12, 0);

    private Account newAccount() {
        return new Account("anna@example.com", "Anna", "hash", Role.USER);
    }

    @Test
    void newAccount_isNotVerified_andNotASpeaker() {
        Account account = newAccount();

        assertThat(account.isEmailVerified()).isFalse();
        assertThat(account.isSpeaker()).isFalse();
        assertThat(account.isVerifiedSpeaker()).isFalse();
    }

    @Test
    void markEmailVerified_keepsTheFirstTime() {
        Account account = newAccount();
        account.markEmailVerified(NOW);
        account.markEmailVerified(NOW.plusDays(1));

        assertThat(account.isEmailVerified()).isTrue();
        assertThat(account.getEmailVerifiedAt()).isEqualTo(NOW);
    }

    @Test
    void verifiedAccount_canBeLinked_andUnlinked() {
        Account account = newAccount();
        account.markEmailVerified(NOW);
        Speaker speaker = new Speaker("Anna Holm");

        account.linkToSpeaker(speaker);
        assertThat(account.isSpeaker()).isTrue();
        assertThat(account.isVerifiedSpeaker()).isTrue();
        assertThat(account.getSpeaker()).isSameAs(speaker);

        account.unlinkSpeaker();
        assertThat(account.isSpeaker()).isFalse();
        // Unlinking also removes the blue check mark
        assertThat(account.isVerifiedSpeaker()).isFalse();
    }

    @Test
    void unverifiedAccount_cannotBeLinked() {
        Account account = newAccount();

        assertThatThrownBy(() -> account.linkToSpeaker(new Speaker("Anna Holm")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(account.isSpeaker()).isFalse();
    }

    @Test
    void alreadyLinkedAccount_cannotBeLinkedToAnotherProfile() {
        Account account = newAccount();
        account.markEmailVerified(NOW);
        Speaker anna = new Speaker("Anna Holm");
        account.linkToSpeaker(anna);

        assertThatThrownBy(() -> account.linkToSpeaker(new Speaker("Jonas Berg")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(account.getSpeaker()).isSameAs(anna);
    }

    @Test
    void speakerEmail_isNormalised_andBlankMeansNone() {
        Speaker speaker = new Speaker("Anna Holm");

        speaker.changeEmail("  Anna@Example.COM ");
        assertThat(speaker.getEmail()).isEqualTo("anna@example.com");

        speaker.changeEmail("   ");
        assertThat(speaker.getEmail()).isNull();
    }
}
