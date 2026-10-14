package com.nomango.nomango.service;

import com.nomango.nomango.dto.MyPageProfileDto;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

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

    private boolean isInternalSocialEmail(String email) {
        return email != null
                && email.toLowerCase(Locale.ROOT).endsWith(INTERNAL_EMAIL_SUFFIX);
    }
}
