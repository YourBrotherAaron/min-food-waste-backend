package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.ChangePassword;
import net.barnowlstudio.food_waste_backend.domain.UpdateUser;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import net.barnowlstudio.food_waste_backend.dto.request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.UpdateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserResponse;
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

    @PutMapping("/me/update")
    public ResponseEntity<Void> updateUser(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        UpdateUser update = UpdateUser.builder()
                .currentEmail(principal.getUsername())
                .email(request.getEmail())
                .name(request.getName())
                .build();

        userService.updateUser(update);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me/update-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        ChangePassword update = ChangePassword.builder()
                .email(principal.getUsername())
                .currentPassword(request.getCurrentPassword())
                .newPassword(request.getNewPassword())
                .build();

        userService.changePassword(update);
        return ResponseEntity.noContent().build();
    }
}
