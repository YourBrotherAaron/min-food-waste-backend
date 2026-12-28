package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.config.mail.EmailMessage;
import net.barnowlstudio.food_waste_backend.config.mail.EmailProperties;
import org.springframework.stereotype.Component;

/**
 * The texts of all account emails. They never contain a name or anything else a stranger could have typed. Tokens
 * go after the #, because browsers don't send that part to a server, so it doesn't end up in logs.
 */
@Component
@RequiredArgsConstructor
public class AccountEmails {
    private final EmailProperties emailProperties;

    public EmailMessage confirmSignup(String to, String rawToken) {
        return new EmailMessage(to, "Confirm your email address", """
                Hello,

                To confirm your email address, open this link and choose your name and password:
                %s/verify-email#token=%s

                The link works for 24 hours. If you didn't ask for this, you can ignore this email.

                Foodie Planner
                """.formatted(emailProperties.frontendUrl(), rawToken));
    }

    public EmailMessage confirmEmailChange(String to, String rawToken) {
        return new EmailMessage(to, "Confirm your new email address", """
                Hello,

                Someone wants to use this email address for their Foodie Planner account.
                If that was you, open this link to confirm it:
                %s/confirm-email#token=%s

                The link works for 24 hours. If it wasn't you, ignore this email and don't open the link.

                Foodie Planner
                """.formatted(emailProperties.frontendUrl(), rawToken));
    }

    /** Goes to the old address, so it has no link: whoever has that inbox may no longer be the owner. */
    public EmailMessage emailChanged(String to) {
        return new EmailMessage(to, "Your email address was changed", """
                Hello,

                Your Foodie Planner account now uses a different email address. You can no longer log in with this one.

                If that was you, you don't have to do anything. If it wasn't you, let us know:
                contact@barnowlstudio.net

                Foodie Planner
                """);
    }

    public EmailMessage resetPassword(String to, String rawToken) {
        return new EmailMessage(to, "Choose a new password", """
                Hello,

                To choose a new password for your Foodie Planner account, open this link:
                %s/reset-password#token=%s

                The link works once and for 1 hour. If you didn't ask for this, you can ignore this email:
                your password hasn't changed.

                Foodie Planner
                """.formatted(emailProperties.frontendUrl(), rawToken));
    }

    public EmailMessage alreadyRegistered(String to) {
        return new EmailMessage(to, "You already have an account", """
                Hello,

                Someone tried to use this email address for a Foodie Planner account, but it already has one.
                If that was you, log in here:
                %s/auth?mode=login

                If it wasn't you, you don't have to do anything: your account hasn't changed.

                Foodie Planner
                """.formatted(emailProperties.frontendUrl()));
    }
}
