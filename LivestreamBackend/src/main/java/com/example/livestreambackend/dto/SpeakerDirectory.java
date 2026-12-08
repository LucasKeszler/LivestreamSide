package com.example.livestreambackend.dto;

import java.util.List;
import java.util.Set;

/**
 * The "Talere" page: the whole alphabet as a filter (like the player archive on a sports site),
 * which letters have speakers, the chosen letter and the speakers to show.
 */
public class SpeakerDirectory {

    /**
     * Every button in the filter, in Danish order. "#" is for names that do not start with a letter.
     */
    public static final List<String> ALPHABET = List.of(
            "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T",
            "U", "V", "W", "X", "Y", "Z", "Æ", "Ø", "Å", "#");

    private final Set<String> availableLetters;
    /**
     * null means "Alle".
     */
    private final String selectedLetter;
    private final List<SpeakerListItem> speakers;

    public SpeakerDirectory(Set<String> availableLetters, String selectedLetter, List<SpeakerListItem> speakers) {
        this.availableLetters = Set.copyOf(availableLetters);
        this.selectedLetter = selectedLetter;
        this.speakers = List.copyOf(speakers);
    }

    public List<String> getAlphabet() {
        return ALPHABET;
    }

    /**
     * True if at least one speaker's name starts with the letter; other letters are shown greyed out.
     */
    public boolean hasLetter(String letter) {
        return availableLetters.contains(letter);
    }

    public String getSelectedLetter() {
        return selectedLetter;
    }

    public boolean isAll() {
        return selectedLetter == null;
    }

    public List<SpeakerListItem> getSpeakers() {
        return speakers;
    }
}
