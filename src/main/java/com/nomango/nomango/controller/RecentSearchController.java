package com.nomango.nomango.controller;

import com.nomango.nomango.dto.RecentSearchResponseDto;
import com.nomango.nomango.service.RecentSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recent-searches")
@RequiredArgsConstructor
public class RecentSearchController {

    private final RecentSearchService recentSearchService;

    @GetMapping
    public ResponseEntity<List<RecentSearchResponseDto>> getRecentSearches(
            @AuthenticationPrincipal String email
    ) {
        return ResponseEntity.ok(recentSearchService.getRecentSearches(email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecentSearch(
            @AuthenticationPrincipal String email,
            @PathVariable Long id
    ) {
        recentSearchService.deleteRecentSearch(email, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearRecentSearches(@AuthenticationPrincipal String email) {
        recentSearchService.clearRecentSearches(email);
        return ResponseEntity.noContent().build();
    }
}
