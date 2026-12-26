package net.barnowlstudio.food_waste_backend.config.mail;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SmtpEmailSender implements EmailSender {
    private final JavaMailSender javaMailSender;
    private final EmailProperties emailProperties;

    @Override
    public void send(EmailMessage message) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(emailProperties.from());
        email.setTo(message.to());
        email.setSubject(message.subject());
        email.setText(message.body());

        javaMailSender.send(email);
    }
}
