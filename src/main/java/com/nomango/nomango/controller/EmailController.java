package com.nomango.nomango.controller;

import com.nomango.nomango.dto.EmailRequestDto;
import com.nomango.nomango.dto.EmailVerifyRequestDto;
import com.nomango.nomango.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    // 인증번호 이메일 발송
    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequestDto request) {
        emailService.sendAuthCode(request.getEmail());
        return ResponseEntity.ok("인증번호가 이메일로 발송되었습니다.");
    }

    // 인증번호 검증
    @PostMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestBody EmailVerifyRequestDto request) {
        boolean result = emailService.verifyCode(request.getEmail(), request.getCode());

        if (result) {
            return ResponseEntity.ok("인증 성공!");
        }

        return ResponseEntity.badRequest().body("인증번호가 틀렸습니다.");
    }
}