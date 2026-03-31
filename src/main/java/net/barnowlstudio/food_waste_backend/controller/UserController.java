package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.ChangePassword;
import net.barnowlstudio.food_waste_backend.domain.UpdateUser;
import net.barnowlstudio.food_waste_backend.dto.Request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.Request.UpdateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserByIdResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me/{id}")
    public ResponseEntity<GetUserByIdResponse> getUserById(@PathVariable Long id){
        GetUserByIdResponse response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        UpdateUser update = UpdateUser.builder()
                .id(id)
                .email(request.getEmail())
                .name(request.getName())
                .build();

        userService.updateUser(update);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/update-password/{id}")
    public ResponseEntity<Void> changePassword(@PathVariable Long id, @Valid @RequestBody ChangePasswordRequest request) {
        ChangePassword update = ChangePassword.builder()
                .id(id)
                .currentPassword(request.getCurrentPassword())
                .newPassword(request.getNewPassword())
                .build();

        userService.changePassword(update);
        return ResponseEntity.noContent().build();
    }
}
