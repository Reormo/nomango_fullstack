package com.nomango.nomango.service;

import com.nomango.nomango.entity.AuthProvider;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PasswordChangeService {
    private static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[@$!%*?&#~]).{10,}$";
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Transactional
    public void changePassword(String authenticatedEmail, String currentPassword, String newPassword) {
        if (authenticatedEmail == null || authenticatedEmail.isBlank()) {
            throw new IllegalArgumentException("로그인이 필요합니다.");
        }
        User user = users.findByEmail(authenticatedEmail)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        if (user.getProvider() != AuthProvider.LOCAL) {
            throw new IllegalArgumentException("소셜 로그인 계정은 비밀번호 변경을 지원하지 않습니다.");
        }
        if (currentPassword == null || !encoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 올바르지 않습니다.");
        }
        if (newPassword == null || !newPassword.matches(PASSWORD_REGEX)) {
            throw new IllegalArgumentException("새 비밀번호는 10자 이상, 영문 대소문자와 특수기호를 포함해야 합니다.");
        }
        if (encoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호와 다른 비밀번호를 사용해 주세요.");
        }
        user.changePassword(encoder.encode(newPassword));
    }
}
