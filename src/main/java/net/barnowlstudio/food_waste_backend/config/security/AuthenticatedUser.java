package net.barnowlstudio.food_waste_backend.config.security;

import org.springframework.security.core.AuthenticatedPrincipal;

/** The logged-in user of a request, taken from the access token without a database lookup. */
public record AuthenticatedUser(Long id) implements AuthenticatedPrincipal {
    @Override
    public String getName() {
        return String.valueOf(id);
    }
}
