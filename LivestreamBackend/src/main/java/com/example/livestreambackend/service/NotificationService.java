package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.NotificationRow;
import com.example.livestreambackend.model.Account;

import java.util.List;

/**
 * "Notifikationer" in the profile menu: short messages to one user, e.g. when the admin approves a speaker profile.
 */
public interface NotificationService {

    /**
     * Gives the user a new, unread notification.
     *
     * @param link where it leads, e.g. "/my-talks"; may be null
     */
    void notify(Account account, String title, String message, String link);

    /**
     * "Tak for dit køb": a notification about a PAID purchase, with a link to the video or the year.
     * Called by PurchaseNotificationListener after the payment has been saved.
     *
     * @throws com.example.livestreambackend.exception.NotFoundException if the purchase does not exist
     * @throws IllegalStateException                                     if the purchase is not PAID
     */
    void notifyPurchasePaid(Long purchaseId);

    /**
     * The user's notifications, newest first. Opening the page counts as reading them, so they are marked
     * as read; the returned rows still say which ones were unread, so the page can highlight them.
     */
    List<NotificationRow> openNotifications(String email);

    /**
     * How many notifications the user has not seen yet (the red dot). 0 for a guest (null e-mail).
     */
    long countUnread(String email);
}
