package com.nomango.nomango.controller;

import com.nomango.nomango.dto.FavoriteStatusDto;
import com.nomango.nomango.dto.FavoritesResponseDto;
import com.nomango.nomango.service.FavoritesService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoritesController {
    private final FavoritesService favoritesService;

    @GetMapping
    public FavoritesResponseDto getFavorites(@AuthenticationPrincipal String email) {
        return favoritesService.getFavorites(email);
    }

    @PutMapping("/places/{placeId}")
    public FavoriteStatusDto like(@AuthenticationPrincipal String email,
                                  @PathVariable Long placeId) {
        return favoritesService.like(email, placeId);
    }

    @DeleteMapping("/places/{placeId}")
    public FavoriteStatusDto unlike(@AuthenticationPrincipal String email,
                                    @PathVariable Long placeId) {
        return favoritesService.unlike(email, placeId);
    }
}
