package com.nomango.nomango.controller;

import com.nomango.nomango.dto.MyPageProfileDto;
import com.nomango.nomango.dto.MyPageStatsDto;
import com.nomango.nomango.service.MyPageProfileService;
import com.nomango.nomango.service.MyPageService;
import com.nomango.nomango.service.PasswordChangeService;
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
    private final PasswordChangeService passwordChangeService;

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

    public record ChangePasswordRequest(String currentPassword, String newPassword) {}

    @PatchMapping("/password")
    public ResponseEntity<String> changePassword(@AuthenticationPrincipal String email,
            @RequestBody ChangePasswordRequest request) {
        if (request == null) throw new IllegalArgumentException("비밀번호 변경 요청을 확인해 주세요.");
        passwordChangeService.changePassword(email, request.currentPassword(), request.newPassword());
        return ResponseEntity.ok("비밀번호가 변경되었습니다.");
    }

    @GetMapping("/stats")
    public ResponseEntity<MyPageStatsDto> getStats(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(myPageService.getMyStats(email));
    }
}
