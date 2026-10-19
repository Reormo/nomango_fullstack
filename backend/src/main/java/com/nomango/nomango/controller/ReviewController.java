package com.nomango.nomango.controller;

import com.nomango.nomango.dto.*;
import com.nomango.nomango.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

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

    @PostMapping(path = "/with-photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReviewResponseDto> addWithPhotos(@AuthenticationPrincipal String email,
            @PathVariable Long placeId, @RequestParam String comment,
            @RequestParam Double rating, @RequestPart("photos") List<MultipartFile> photos) {
        return ResponseEntity.ok(reviewService.addReviewWithPhotos(email, placeId,
                new ReviewRequestDto(comment, rating), photos));
    }

    @GetMapping("/paged")
    public ResponseEntity<ReviewPageDto> getPaged(@PathVariable Long placeId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(reviewService.getReviewPage(placeId, page, size));
    }

    @GetMapping
    public ResponseEntity<List<ReviewResponseDto>> getList(@PathVariable Long placeId) {
        return ResponseEntity.ok(reviewService.getReviews(placeId));
    }
}