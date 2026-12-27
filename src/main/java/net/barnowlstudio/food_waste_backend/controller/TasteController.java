package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.TasteService;
import net.barnowlstudio.food_waste_backend.config.security.AuthenticatedUser;
import net.barnowlstudio.food_waste_backend.domain.Taste;
import net.barnowlstudio.food_waste_backend.dto.TasteDTO;
import net.barnowlstudio.food_waste_backend.mapper.TasteMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me/taste")
@RequiredArgsConstructor
public class TasteController {
    private final TasteService tasteService;
    private final TasteMapper tasteMapper;

    @GetMapping
    public ResponseEntity<TasteDTO> getTaste(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(tasteMapper.toDTO(tasteService.getTaste(user.id())));
    }

    @PutMapping
    public ResponseEntity<TasteDTO> saveTaste(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody TasteDTO request
    ) {
        Taste saved = tasteService.saveTaste(user.id(), tasteMapper.toDomain(request));
        return ResponseEntity.ok(tasteMapper.toDTO(saved));
    }
}
