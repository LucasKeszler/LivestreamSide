package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * The user's notifications, newest first. By e-mail, so the logged-in user needs no extra lookup.
     */
    List<Notification> findByAccountEmailOrderByCreatedAtDescIdDesc(String email);

    /**
     * Unread notifications – the number in the red dot on the profile icon.
     */
    long countByAccountEmailAndReadAtIsNull(String email);
}
