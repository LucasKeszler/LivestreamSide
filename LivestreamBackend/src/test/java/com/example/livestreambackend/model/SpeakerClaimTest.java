package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The state machine of a "Gør krav på profilen" request: PENDING → APPROVED or REJECTED.
 */
class SpeakerClaimTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 7, 12, 0);

    private SpeakerClaim newClaim() {
        return new SpeakerClaim(new Account("per@example.com", "Per", "hash", Role.USER),
                new Speaker("Per Olsen"), "Jeg holdt foredraget", NOW);
    }

    @Test
    void newClaim_isPending() {
        SpeakerClaim claim = newClaim();

        assertThat(claim.getStatus()).isEqualTo(SpeakerClaimStatus.PENDING);
        assertThat(claim.isPending()).isTrue();
        assertThat(claim.getCreatedAt()).isEqualTo(NOW);
        assertThat(claim.getDecidedAt()).isNull();
    }

    @Test
    void approve_fromPending() {
        SpeakerClaim claim = newClaim();
        claim.approve(NOW.plusHours(1));

        assertThat(claim.getStatus()).isEqualTo(SpeakerClaimStatus.APPROVED);
        assertThat(claim.getDecidedAt()).isEqualTo(NOW.plusHours(1));
    }

    @Test
    void reject_fromPending() {
        SpeakerClaim claim = newClaim();
        claim.reject(NOW.plusHours(1));

        assertThat(claim.getStatus()).isEqualTo(SpeakerClaimStatus.REJECTED);
    }

    @Test
    void decidedClaim_cannotChangeAgain_andKeepsItsStatus() {
        SpeakerClaim claim = newClaim();
        claim.reject(NOW);

        assertThatThrownBy(() -> claim.approve(NOW)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> claim.reject(NOW)).isInstanceOf(IllegalStateException.class);
        assertThat(claim.getStatus()).isEqualTo(SpeakerClaimStatus.REJECTED);
    }
}
