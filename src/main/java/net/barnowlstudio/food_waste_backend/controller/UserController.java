package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.config.security.AuthenticatedUser;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.DeleteAccountRequest;
import net.barnowlstudio.food_waste_backend.dto.request.UpdateUnitsRequest;
import net.barnowlstudio.food_waste_backend.dto.request.UpdateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserResponse;
import net.barnowlstudio.food_waste_backend.mapper.UserMapper;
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
    private final UserMapper userMapper;
    private final AuthSessionResponses authSessionResponses;

    @GetMapping("/me")
    public ResponseEntity<GetUserResponse> getUser(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(userMapper.domainToDTO(userService.getUserById(user.id())));
    }

    @PatchMapping("/me/update")
    public ResponseEntity<AuthResponse> updateUser(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        User updated = userService.updateUser(
                user.id(), request.getEmail(), request.getName(), request.getCurrentPassword());
        return ResponseEntity.ok(userMapper.toAuthResponse(updated));
    }

    @PutMapping("/me/units")
    public ResponseEntity<AuthResponse> updateUnits(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody UpdateUnitsRequest request
    ) {
        return ResponseEntity.ok(userMapper.toAuthResponse(userService.updateUnits(user.id(), request.units())));
    }

    @PatchMapping("/me/update-password")
    public ResponseEntity<AuthResponse> changePassword(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        AuthSession session = userService.changePassword(
                user.id(), request.getCurrentPassword(), request.getNewPassword());

        return authSessionResponses.signedIn(session);
    }

    // Not DELETE: that doesn't reliably carry a body, and the password doesn't belong in the address
    @PostMapping("/me/delete")
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody DeleteAccountRequest request
    ) {
        userService.deleteAccount(user.id(), request.password());

        return authSessionResponses.signedOut();
    }
}
