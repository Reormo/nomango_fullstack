package com.nomango.nomango.controller;

import com.nomango.nomango.dto.MyPageProfileDto;
import com.nomango.nomango.dto.MyPageStatsDto;
import com.nomango.nomango.service.MyPageProfileService;
import com.nomango.nomango.service.MyPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mypage")
@RequiredArgsConstructor
public class MyPageController {
    private final MyPageService myPageService;
    private final MyPageProfileService myPageProfileService;

    @GetMapping("/profile")
    public ResponseEntity<MyPageProfileDto> getProfile(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(myPageProfileService.getMyProfile(email));
    }

    public record UpdateNicknameRequest(String nickname) {}

    @PatchMapping("/profile")
    public ResponseEntity<MyPageProfileDto> updateProfile(@AuthenticationPrincipal String email,
            @RequestBody UpdateNicknameRequest request) {
        if (request == null) throw new IllegalArgumentException("닉네임을 입력해 주세요.");
        return ResponseEntity.ok(myPageProfileService.updateNickname(email, request.nickname()));
    }

    @GetMapping("/stats")
    public ResponseEntity<MyPageStatsDto> getStats(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(myPageService.getMyStats(email));
    }
}
