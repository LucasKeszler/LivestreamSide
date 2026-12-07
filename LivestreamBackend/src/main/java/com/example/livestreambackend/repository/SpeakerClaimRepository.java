package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.SpeakerClaim;
import com.example.livestreambackend.model.SpeakerClaimStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpeakerClaimRepository extends JpaRepository<SpeakerClaim, Long> {

    /**
     * The open requests for the admin page, oldest first, with account and speaker loaded.
     */
    @EntityGraph(attributePaths = {"account", "speaker"})
    List<SpeakerClaim> findByStatusOrderByCreatedAtAsc(SpeakerClaimStatus status);

    /**
     * One request with account and speaker loaded, for approving or rejecting it.
     */
    @EntityGraph(attributePaths = {"account", "speaker"})
    Optional<SpeakerClaim> findWithAccountAndSpeakerById(Long id);

    /**
     * Does the user already have an open request for this profile? (only one at a time)
     */
    boolean existsByAccountAndSpeakerAndStatus(Account account, Speaker speaker, SpeakerClaimStatus status);

    /**
     * How many requests wait for the admin (shown on the admin tab).
     */
    long countByStatus(SpeakerClaimStatus status);
}
