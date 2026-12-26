package net.barnowlstudio.food_waste_backend.config.mail;

/** Publish this inside a transaction: the email goes out once that transaction has committed. */
public record EmailRequested(EmailMessage message) {}
