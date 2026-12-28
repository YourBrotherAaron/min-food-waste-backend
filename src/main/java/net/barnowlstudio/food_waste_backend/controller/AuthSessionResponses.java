package net.barnowlstudio.food_waste_backend.controller;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.config.security.AuthCookieFactory;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import net.barnowlstudio.food_waste_backend.mapper.UserMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/** The answers to requests that open, refresh or end a session, with both cookies. */
@Component
@RequiredArgsConstructor
public class AuthSessionResponses {
    private final AuthCookieFactory authCookieFactory;
    private final UserMapper userMapper;

    public ResponseEntity<AuthResponse> signedIn(AuthSession session) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authCookieFactory.createAccessCookie(session.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, authCookieFactory.createRefreshCookie(session.refreshToken()).toString())
                .body(userMapper.toAuthResponse(session.user()));
    }

    public ResponseEntity<Void> signedOut() {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authCookieFactory.clearAccessCookie().toString())
                .header(HttpHeaders.SET_COOKIE, authCookieFactory.clearRefreshCookie().toString())
                .build();
    }
}
