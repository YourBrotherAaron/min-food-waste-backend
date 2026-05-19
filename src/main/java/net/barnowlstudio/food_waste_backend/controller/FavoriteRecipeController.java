package net.barnowlstudio.food_waste_backend.controller;


import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.FavoriteRecipeService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import net.barnowlstudio.food_waste_backend.dto.DetailedRecipeDTO;
import net.barnowlstudio.food_waste_backend.mapper.DetailedRecipeMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteRecipeController {

    private final FavoriteRecipeService favoriteRecipeService;
    private final DetailedRecipeMapper detailedRecipeMapper;

    @GetMapping("/me")
    public ResponseEntity<List<DetailedRecipeDTO>> getFavorites(
            @AuthenticationPrincipal UserPrincipal principal
            ) {
        List<DetailedRecipe> responses =  favoriteRecipeService.getFavorites(
                principal.getUsername()
        );

        return ResponseEntity.ok(
                responses.stream()
                        .map(detailedRecipeMapper::toDTO)
                        .toList()
        );
    }

    @PostMapping("/{externalId}")
    public ResponseEntity<DetailedRecipeDTO> addFavorite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long externalId
    ) {
        DetailedRecipe response = favoriteRecipeService.addFavorite(principal.getUsername(), externalId);

        return ResponseEntity.ok(detailedRecipeMapper.toDTO(response));
    }

    @DeleteMapping("{externalId}")
    public ResponseEntity<Void> removeFavorite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long externalId
    ) {
        favoriteRecipeService.removeFavorite(principal.getUsername(), externalId);
        return ResponseEntity.noContent().build();
    }

}
