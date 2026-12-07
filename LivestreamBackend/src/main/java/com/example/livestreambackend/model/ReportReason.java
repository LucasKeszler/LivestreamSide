package com.example.livestreambackend.model;

/**
 * Why a user reports a comment ("Rapportér kommentar").
 */
public enum ReportReason {
    SPAM("Spam eller reklame"),
    HATE("Hadefuldt eller krænkende"),
    HARASSMENT("Chikane eller mobning"),
    MISINFORMATION("Falsk eller vildledende"),
    OTHER("Andet");

    private final String label;

    ReportReason(String label) {
        this.label = label;
    }

    /**
     * The Danish text shown to the user and the admin.
     */
    public String getLabel() {
        return label;
    }
}
