package com.nomango.nomango.service;

import com.nomango.nomango.dto.PasswordResetRequestDto;
import com.nomango.nomango.entity.AuthProvider;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class PasswordResetService {

    private static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[@$!%*?&#~]).{10,}$";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void resetPassword(PasswordResetRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("비밀번호 재설정 요청이 비어 있습니다.");
        }

        String email = normalizeEmail(request.getEmail());

        if (!emailService.isEmailVerified(email)) {
            throw new IllegalArgumentException("이메일 인증을 먼저 완료해주세요.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("가입된 사용자를 찾을 수 없습니다."));

        if (user.getProvider() != AuthProvider.LOCAL) {
            throw new IllegalArgumentException("소셜 로그인 계정은 해당 로그인 제공자를 이용해주세요.");
        }

        String newPassword = request.getNewPassword();
        if (newPassword == null || !newPassword.matches(PASSWORD_REGEX)) {
            throw new IllegalArgumentException("비밀번호는 10자리 이상, 대소문자, 특수기호를 포함해야 합니다.");
        }

        user.changePassword(passwordEncoder.encode(newPassword));
        emailService.consumeVerification(email);
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("이메일을 입력해주세요.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
