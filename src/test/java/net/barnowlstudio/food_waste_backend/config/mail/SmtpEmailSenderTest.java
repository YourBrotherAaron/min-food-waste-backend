package net.barnowlstudio.food_waste_backend.config.mail;

import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.GenericContainer;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/** The only test that really sends: to Mailpit, a mail server that keeps every email instead of delivering it. */
class SmtpEmailSenderTest {

    @Test
    void send_ShouldDeliverTheEmail() {
        try (GenericContainer<?> mailpit = new GenericContainer<>("axllent/mailpit:v1.34").withExposedPorts(1025, 8025)) {
            mailpit.start();
            JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
            javaMailSender.setHost(mailpit.getHost());
            javaMailSender.setPort(mailpit.getMappedPort(1025));
            EmailSender emailSender = new SmtpEmailSender(javaMailSender,
                    new EmailProperties("noreply@foodieplanner.test", "http://localhost:3060", Duration.ofMinutes(1)));

            emailSender.send(new EmailMessage("jane@email.com", "Hello", "Open this link"));

            String received = RestClient.create("http://%s:%d".formatted(mailpit.getHost(), mailpit.getMappedPort(8025)))
                    .get().uri("/api/v1/message/latest").retrieve().body(String.class);
            assertNotNull(received);
            assertTrue(received.contains("noreply@foodieplanner.test"));
            assertTrue(received.contains("jane@email.com"));
            assertTrue(received.contains("\"Subject\":\"Hello\""));
            assertTrue(received.contains("Open this link"));
        }
    }

    @Test
    void emailMessage_ShouldNotShowTheLinkInLogs() {
        EmailMessage message = new EmailMessage("jane@email.com", "Hello", "secret-link");

        assertEquals("EmailMessage[redacted]", message.toString());
        assertFalse(new EmailRequested(message).toString().contains("secret-link"));
    }
}
