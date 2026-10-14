package com.nomango.nomango.controller;

import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.service.RecentPlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recent-places")
@RequiredArgsConstructor
public class RecentPlaceController {
    private final RecentPlaceService recentPlaceService;

    @GetMapping
    public ResponseEntity<List<PlaceResponseDto>> getRecentList(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(recentPlaceService.getRecentPlaces(email));
    }
}