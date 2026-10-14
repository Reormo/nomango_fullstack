package com.nomango.nomango.controller;

import com.nomango.nomango.dto.LoginRequestDto;
import com.nomango.nomango.dto.OAuthAuthorizeResponseDto;
import com.nomango.nomango.dto.OAuthLoginRequestDto;
import com.nomango.nomango.dto.PasswordResetRequestDto;
import com.nomango.nomango.dto.SignupRequestDto;
import com.nomango.nomango.dto.SocialLoginResponseDto;
import com.nomango.nomango.service.GoogleLoginService;
import com.nomango.nomango.service.KakaoLoginService;
import com.nomango.nomango.service.LoginService;
import com.nomango.nomango.service.PasswordResetService;
import com.nomango.nomango.service.SignupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SignupService signupService;
    private final LoginService loginService;
    private final KakaoLoginService kakaoLoginService;
    private final GoogleLoginService googleLoginService;
    private final PasswordResetService passwordResetService;

    public AuthController(
            SignupService signupService,
            LoginService loginService,
            KakaoLoginService kakaoLoginService,
            GoogleLoginService googleLoginService,
            PasswordResetService passwordResetService
    ) {
        this.signupService = signupService;
        this.loginService = loginService;
        this.kakaoLoginService = kakaoLoginService;
        this.googleLoginService = googleLoginService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody SignupRequestDto request) {
        signupService.signup(request);
        return ResponseEntity.ok("회원가입이 완료되었습니다.");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequestDto request) {
        String token = loginService.login(request);
        return ResponseEntity.ok(token);
    }

    @PatchMapping("/password/reset")
    public ResponseEntity<String> resetPassword(@RequestBody PasswordResetRequestDto request) {
        passwordResetService.resetPassword(request);
        return ResponseEntity.ok("비밀번호가 변경되었습니다.");
    }

    @GetMapping("/kakao/authorize")
    public ResponseEntity<OAuthAuthorizeResponseDto> kakaoAuthorize() {
        return ResponseEntity.ok(kakaoLoginService.getAuthorizationInfo());
    }

    @PostMapping("/kakao/login")
    public ResponseEntity<SocialLoginResponseDto> kakaoLogin(@RequestBody OAuthLoginRequestDto request) {
        return ResponseEntity.ok(kakaoLoginService.login(request));
    }

    @GetMapping("/google/authorize")
    public ResponseEntity<OAuthAuthorizeResponseDto> googleAuthorize() {
        return ResponseEntity.ok(googleLoginService.getAuthorizationInfo());
    }

    @PostMapping("/google/login")
    public ResponseEntity<SocialLoginResponseDto> googleLogin(@RequestBody OAuthLoginRequestDto request) {
        return ResponseEntity.ok(googleLoginService.login(request));
    }
}
