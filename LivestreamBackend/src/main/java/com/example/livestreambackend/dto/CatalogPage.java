package com.example.livestreambackend.dto;

import java.util.List;

/**
 * What the front page shows: the buttons for every year, and the videos of the one year that is selected.
 * Showing one year at a time keeps the page short, also when there are many years of videos.
 * The "Alle videoer" button (?all=true) shows every year at once instead, newest first.
 */
public class CatalogPage {

    private final List<Integer> years;
    private final List<YearVideoGroup> groups;
    private final boolean showingAll;

    /**
     * One year selected (the year buttons).
     */
    public CatalogPage(List<Integer> years, YearVideoGroup selected) {
        this(years, selected == null ? List.of() : List.of(selected), false);
    }

    private CatalogPage(List<Integer> years, List<YearVideoGroup> groups, boolean showingAll) {
        this.years = List.copyOf(years);
        this.groups = List.copyOf(groups);
        this.showingAll = showingAll;
    }

    /**
     * Every year at once ("Alle videoer"), in the order given (newest first).
     */
    public static CatalogPage all(List<Integer> years, List<YearVideoGroup> groups) {
        return new CatalogPage(years, groups, true);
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
     * The years shown on the page: one when a year is selected, all of them with "Alle videoer".
     */
    public List<YearVideoGroup> getGroups() {
        return groups;
    }

    /**
     * The selected year with its videos, or null if there are no events or every year is shown.
     */
    public YearVideoGroup getSelected() {
        return showingAll || groups.isEmpty() ? null : groups.getFirst();
    }

    /**
     * True when the "Alle videoer" button is selected.
     */
    public boolean isShowingAll() {
        return showingAll;
    }

    public boolean isEmpty() {
        return groups.isEmpty();
    }

    /**
     * True for the year whose button should be shown as selected (never while every year is shown).
     */
    public boolean isSelected(int year) {
        YearVideoGroup selected = getSelected();
        return selected != null && selected.getYear() == year;
    }
}
