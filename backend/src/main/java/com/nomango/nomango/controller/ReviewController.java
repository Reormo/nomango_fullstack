package com.nomango.nomango.controller;

import com.nomango.nomango.dto.*;
import com.nomango.nomango.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/places/{placeId}/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<String> add(@AuthenticationPrincipal String email,
                                      @PathVariable Long placeId,
                                      @RequestBody ReviewRequestDto dto) {
        reviewService.addReview(email, placeId, dto);
        return ResponseEntity.ok("리뷰 작성 완료");
    }

    @GetMapping
    public ResponseEntity<List<ReviewResponseDto>> getList(@PathVariable Long placeId) {
        return ResponseEntity.ok(reviewService.getReviews(placeId));
    }
}