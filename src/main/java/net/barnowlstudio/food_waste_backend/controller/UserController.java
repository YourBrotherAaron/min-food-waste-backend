package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.IUserService;
import net.barnowlstudio.food_waste_backend.dto.Request.CreateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.response.CreateUserResponse;
import net.barnowlstudio.food_waste_backend.dto.response.GetUserByIdResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
public class UserController {
    private final IUserService userService;

    public UserController(IUserService userService){
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<CreateUserResponse> createUser(@Valid @RequestBody CreateUserRequest request){
        CreateUserResponse response = userService.createUser(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetUserByIdResponse> getUserById(@PathVariable Long id){
        GetUserByIdResponse response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }
}
