package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.Speaker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpeakerRepository extends JpaRepository<Speaker, Long> {

    /**
     * All speakers sorted by name, for the admin list and the speaker picker in the video form.
     */
    List<Speaker> findAllByOrderByNameAsc();

    /**
     * Is the name already used by a speaker? Ignores upper/lower case, so "anna holm" equals "Anna Holm".
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Same as above, but ignores the speaker being edited, so it can keep its own name.
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    /**
     * The speaker with this e-mail (already normalised), used to link a verified account to its profile.
     */
    Optional<Speaker> findByEmail(String email);

    /**
     * Is the e-mail already used by another speaker? (Speaker.email is unique)
     */
    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByEmail(String email);
}
