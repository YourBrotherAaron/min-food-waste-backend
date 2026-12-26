package net.barnowlstudio.food_waste_backend.config.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sends emails in the background and only after the commit: nobody gets a link for something that was rolled back,
 * and a slow mail server never keeps a request or a database connection waiting.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailRequestedListener {
    private final EmailSender emailSender;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(EmailRequested event) {
        try {
            emailSender.send(event.message());
        } catch (RuntimeException e) {
            // Only the type: the message of a mail error can contain the address. The user can ask for a new email.
            log.warn("Email could not be sent, type={}", e.getClass().getSimpleName());
        }
    }
}
