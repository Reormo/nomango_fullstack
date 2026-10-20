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

    public record RecordVisitRequest(Long placeId) {}

    @PostMapping
    public ResponseEntity<String> recordVisit(@AuthenticationPrincipal String email,
                                              @RequestBody RecordVisitRequest request) {
        if (request == null || request.placeId() == null || request.placeId() <= 0) {
            throw new IllegalArgumentException("방문한 장소를 확인해 주세요.");
        }
        recentPlaceService.addRecentPlace(email, request.placeId());
        return ResponseEntity.ok("최근 본 장소 기록 완료");
    }

    @GetMapping
    public ResponseEntity<List<PlaceResponseDto>> getRecentList(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(recentPlaceService.getRecentPlaces(email));
    }
}