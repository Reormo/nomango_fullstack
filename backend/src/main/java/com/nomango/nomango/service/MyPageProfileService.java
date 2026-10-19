package com.nomango.nomango.service;

import com.nomango.nomango.dto.MyPageProfileDto;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyPageProfileService {

    private static final String INTERNAL_EMAIL_SUFFIX = "@nomango.local";

    private final UserRepository userRepository;

    public MyPageProfileDto getMyProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        boolean emailAvailable = !isInternalSocialEmail(user.getEmail());

        return MyPageProfileDto.builder()
                .nickname(user.getNickname())
                .email(emailAvailable ? user.getEmail() : null)
                .emailAvailable(emailAvailable)
                .provider(user.getProvider())
                .build();
    }

    @Transactional
    public MyPageProfileDto updateNickname(String email, String newNickname) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "사용자를 확인할 수 없습니다."));
        if (newNickname == null || newNickname.isBlank()) {
            throw new IllegalArgumentException("닉네임을 입력해 주세요.");
        }
        String nickname = newNickname.trim();
        if (nickname.length() < 2 || nickname.length() > 20) {
            throw new IllegalArgumentException("닉네임은 2~20자로 입력해 주세요.");
        }
        user.changeNickname(nickname);
        return getMyProfile(email);
    }

    private boolean isInternalSocialEmail(String email) {
        return email != null
                && email.toLowerCase(Locale.ROOT).endsWith(INTERNAL_EMAIL_SUFFIX);
    }
}
