package net.barnowlstudio.food_waste_backend.domain;

public record RotatedSession(User user, IssuedRefreshToken refreshToken) {
    @Override
    public String toString() {
        return "RotatedSession[redacted]";
    }
}
