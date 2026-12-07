package com.example.livestreambackend.dto;

import java.util.List;

/**
 * What the front page shows: the buttons for every year, and the videos of the one year that is selected.
 * Showing one year at a time keeps the page short, also when there are many years of videos.
 */
public class CatalogPage {

    private final List<Integer> years;
    private final YearVideoGroup selected;

    public CatalogPage(List<Integer> years, YearVideoGroup selected) {
        this.years = List.copyOf(years);
        this.selected = selected;
    }

    /**
     * No events yet: no year buttons and nothing selected.
     */
    public static CatalogPage empty() {
        return new CatalogPage(List.of(), null);
    }

    /**
     * Every year that has an event, newest first. One button each.
     */
    public List<Integer> getYears() {
        return years;
    }

    /**
     * The selected year with its videos, or null if there are no events.
     */
    public YearVideoGroup getSelected() {
        return selected;
    }

    public boolean isEmpty() {
        return selected == null;
    }

    /**
     * True for the year whose button should be shown as selected.
     */
    public boolean isSelected(int year) {
        return selected != null && selected.getYear() == year;
    }
}
