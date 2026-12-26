package net.barnowlstudio.food_waste_backend.domain;

public record AuthSession(User user, String accessToken, IssuedRefreshToken refreshToken) {
    @Override
    public String toString() {
        return "AuthSession[redacted]";
    }
}
