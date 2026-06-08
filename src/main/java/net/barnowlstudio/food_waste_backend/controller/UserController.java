package net.barnowlstudio.food_waste_backend.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import net.barnowlstudio.food_waste_backend.dto.request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.UpdateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @Value("${jwt.expiration}")
    private long maxAge;

    @Value("${jwt.cookie.secure}")
    private boolean cookieSecure;

    @GetMapping("/me")
    public ResponseEntity<GetUserResponse> getUser(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        User response = userService.getUserByEmail(principal.getUsername());
        return ResponseEntity.ok(GetUserResponse.builder()
                .id(response.getId())
                .name(response.getName())
                .email(response.getEmail())
                .build());
    }

    @PatchMapping("/me/update")
    public ResponseEntity<AuthResponse> updateUser(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateUserRequest request,
            HttpServletResponse response
    ) {
        AuthResponse authResponse = userService.updateUser(principal.getUsername(), request.getEmail(), request.getName());
        addJwtCookie(response, authResponse.getToken(), maxAge);
        return ResponseEntity.ok(new AuthResponse(authResponse.getId(), authResponse.getName(), authResponse.getEmail(), null));
    }

    private void addJwtCookie(HttpServletResponse response, String token, long maxAge) {
        ResponseCookie cookie = ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(maxAge)
                .sameSite("Strict")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    @PatchMapping("/me/update-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        userService.changePassword(principal.getUsername(), request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.noContent().build();
    }
}
