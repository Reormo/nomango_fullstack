package com.nomango.nomango.controller;

import com.nomango.nomango.dto.MyReviewPageDto;
import com.nomango.nomango.service.MyReviewQueryService;
import com.nomango.nomango.service.ReviewService;
import com.nomango.nomango.dto.ReviewRequestDto;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mypage/reviews")
@RequiredArgsConstructor
public class MyReviewController {
    private final MyReviewQueryService query;
    private final ReviewService mutations;

    @PatchMapping("/{reviewId}")
    public void editMyReview(@AuthenticationPrincipal String email,
            @PathVariable Long reviewId, @RequestBody ReviewRequestDto request) {
        mutations.editOwnedReview(email, reviewId, request);
    }

    @DeleteMapping("/{reviewId}")
    public void deleteMyReview(@AuthenticationPrincipal String email,
            @PathVariable Long reviewId) {
        mutations.deleteOwnedReview(email, reviewId);
    }

    @GetMapping
    public MyReviewPageDto getMyReviews(@AuthenticationPrincipal String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return query.list(email, page, size);
    }
}
