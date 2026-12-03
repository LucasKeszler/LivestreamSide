package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.Speaker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpeakerRepository extends JpaRepository<Speaker, Long> {

    /** Finds a speaker by name, ignoring upper/lower case, so "mette hansen" reuses "Mette Hansen". */
    Optional<Speaker> findFirstByNameIgnoreCase(String name);
}
