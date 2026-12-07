package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Speaker;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByEmail(String email);

    boolean existsByEmail(String email);

    /**
     * The account linked to a speaker profile (the speaker's own account), if any.
     */
    Optional<Account> findBySpeaker(Speaker speaker);

    /**
     * True if an account is linked to the speaker profile (the profile gets the blue check mark).
     */
    boolean existsBySpeaker(Speaker speaker);

    /**
     * All accounts that are linked to a speaker, with the speaker loaded, for the admin list of speakers.
     */
    @EntityGraph(attributePaths = "speaker")
    List<Account> findBySpeakerIsNotNull();

    /**
     * The account with its speaker profile loaded, for "Mine foredrag" and "Min konto".
     */
    @EntityGraph(attributePaths = "speaker")
    Optional<Account> findWithSpeakerByEmail(String email);
}
