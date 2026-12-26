package net.barnowlstudio.food_waste_backend.config.mail;

public record EmailMessage(String to, String subject, String body) {
    // The body can contain a link that opens an account
    @Override
    public String toString() {
        return "EmailMessage[redacted]";
    }
}
