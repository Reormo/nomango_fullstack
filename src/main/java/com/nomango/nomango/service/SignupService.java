package com.nomango.nomango.service;

import com.nomango.nomango.dto.SignupRequestDto;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class SignupService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public SignupService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public void signup(SignupRequestDto request) {
        String email = normalizeEmail(request.getEmail());

        if (!emailService.isEmailVerified(email)) {
            throw new IllegalArgumentException("이메일 인증(6자리)을 먼저 완료해주세요.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }

        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[@$!%*?&#~]).{10,}$";
        if (request.getPassword() == null || !request.getPassword().matches(regex)) {
            throw new IllegalArgumentException("비밀번호는 10자리 이상, 대소문자, 특수기호를 포함해야 합니다.");
        }

        userRepository.save(User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .nickname(request.getNickname())
                .build());

        emailService.consumeVerification(email);
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("이메일을 입력해주세요.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
