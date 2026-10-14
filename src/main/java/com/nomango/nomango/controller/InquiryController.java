package com.nomango.nomango.controller;

import com.nomango.nomango.dto.*;
import com.nomango.nomango.service.InquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inquiries")
@RequiredArgsConstructor
public class InquiryController {
    private final InquiryService inquiryService;

    // 유저: 생성
    @PostMapping
    public ResponseEntity<String> create(@AuthenticationPrincipal String email, @RequestBody InquiryRequestDto dto) {
        inquiryService.createInquiry(email, dto);
        return ResponseEntity.ok("문의 접수 완료");
    }

    // 유저: 내 문의 조회
    @GetMapping
    public ResponseEntity<List<InquiryResponseDto>> getMyList(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(inquiryService.getMyInquiries(email));
    }

    // 관리자: 전체 문의 조회
    @GetMapping("/admin")
    public ResponseEntity<List<InquiryResponseDto>> getAllList() {
        return ResponseEntity.ok(inquiryService.getAllInquiries());
    }

    // 관리자: 답변 달기
    @PostMapping("/admin/{id}/answer")
    public ResponseEntity<String> reply(@PathVariable Long id, @RequestBody String answer) {
        inquiryService.replyInquiry(id, answer);
        return ResponseEntity.ok("답변 등록 완료");
    }
}