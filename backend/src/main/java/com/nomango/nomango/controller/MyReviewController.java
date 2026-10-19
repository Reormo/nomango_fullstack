package com.nomango.nomango.controller;

import com.nomango.nomango.dto.MyReviewPageDto;
import com.nomango.nomango.service.MyReviewQueryService;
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

    @GetMapping
    public MyReviewPageDto getMyReviews(@AuthenticationPrincipal String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return query.list(email, page, size);
    }
}
