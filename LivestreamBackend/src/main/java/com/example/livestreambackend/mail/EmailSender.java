package com.example.livestreambackend.mail;

/**
 * Sends e-mails (for example receipts).
 * <p>
 * Same Strategy pattern as {@code PaymentProvider} and {@code VideoProvider}: the services only know
 * this interface. Today {@link FakeEmailSender} keeps the mails in a test mailbox. When a real mail
 * service is chosen, a new implementation (for example SMTP) replaces it without changing the services.
 */
public interface EmailSender {

    /**
     * @param to      the recipient's e-mail address
     * @param subject the subject line
     * @param body    the text of the mail (plain text)
     */
    void send(String to, String subject, String body);
}
