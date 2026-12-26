package net.barnowlstudio.food_waste_backend.config.mail;

public interface EmailSender {
    void send(EmailMessage message);
}
