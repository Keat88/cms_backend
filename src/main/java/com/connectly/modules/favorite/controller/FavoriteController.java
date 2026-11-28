package com.connectly.modules.favorite.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connectly.common.response.ApiResponse;
import com.connectly.modules.favorite.dto.response.FavoriteResponse;
import com.connectly.modules.favorite.service.FavoriteService;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{contactId}")
    public ResponseEntity<ApiResponse<FavoriteResponse>> addFavorite(Authentication auth, @PathVariable Long contactId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Contact added to favorites",
                favoriteService.addFavorite(auth.getName(), contactId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FavoriteResponse>>> getMyFavorites(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Favorites retrieved successfully",
                favoriteService.getMyFavorites(auth.getName())));
    }

    @DeleteMapping("/{contactId}")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(Authentication auth, @PathVariable Long contactId) {
        favoriteService.removeFavorite(auth.getName(), contactId);
        return ResponseEntity.ok(ApiResponse.success("Favorite removed successfully", null));
    }
}
