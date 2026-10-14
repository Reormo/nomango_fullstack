package com.nomango.nomango.service;

import com.nomango.nomango.dto.SocialLoginResponseDto;
import com.nomango.nomango.entity.AuthProvider;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import com.nomango.nomango.security.JwtProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
public class SocialLoginUserService {

    private static final int MAX_NICKNAME_LENGTH = 20;
    private static final int MAX_EMAIL_LENGTH = 255;
    private static final String INTERNAL_EMAIL_DOMAIN = "nomango.local";

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    public SocialLoginUserService(
            UserRepository userRepository,
            JwtProvider jwtProvider,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public SocialLoginResponseDto loginOrCreate(
            AuthProvider provider,
            String providerId,
            String verifiedEmail,
            String nickname
    ) {
        validateIdentity(provider, providerId);

        User existingSocialUser = userRepository
                .findByProviderAndProviderId(provider, providerId)
                .orElse(null);
        if (existingSocialUser != null) {
            syncNickname(existingSocialUser, nickname);
            return createLoginResponse(existingSocialUser, false);
        }

        String email = resolveEmail(provider, providerId, verifiedEmail);
        if (userRepository.existsByEmail(email)) {
            if (StringUtils.hasText(verifiedEmail)) {
                throw new IllegalArgumentException(
                        "이미 같은 이메일로 가입된 계정이 있습니다. 기존 로그인 방식으로 로그인한 뒤 계정 연결 기능을 이용해주세요."
                );
            }
            throw new IllegalStateException("소셜 로그인 내부 계정 식별자가 이미 사용 중입니다.");
        }

        User user = userRepository.save(User.builder()
                .email(email)
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .nickname(normalizeNickname(provider, nickname))
                .provider(provider)
                .providerId(providerId)
                .build());

        return createLoginResponse(user, true);
    }

    private void validateIdentity(AuthProvider provider, String providerId) {
        if (provider == null || provider == AuthProvider.LOCAL) {
            throw new IllegalArgumentException("소셜 로그인 provider가 유효하지 않습니다.");
        }
        if (!StringUtils.hasText(providerId)) {
            throw new IllegalStateException("소셜 로그인 회원번호를 확인할 수 없습니다.");
        }
    }

    private void syncNickname(User user, String nickname) {
        if (!StringUtils.hasText(nickname)) {
            return;
        }

        String normalizedNickname = normalizeNickname(user.getProvider(), nickname);
        if (!normalizedNickname.equals(user.getNickname())) {
            user.changeNickname(normalizedNickname);
        }
    }

    private String resolveEmail(AuthProvider provider, String providerId, String verifiedEmail) {
        if (StringUtils.hasText(verifiedEmail)) {
            return verifiedEmail.trim().toLowerCase(Locale.ROOT);
        }
        return createInternalEmail(provider, providerId);
    }

    private String createInternalEmail(AuthProvider provider, String providerId) {
        String prefix = provider.name().toLowerCase(Locale.ROOT) + "_";
        String suffix = "@" + INTERNAL_EMAIL_DOMAIN;
        String safeProviderId = providerId.replaceAll("[^A-Za-z0-9_-]", "_");
        String candidate = prefix + safeProviderId + suffix;
        if (candidate.length() <= MAX_EMAIL_LENGTH) {
            return candidate;
        }
        return prefix + sha256(providerId) + suffix;
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 해시를 사용할 수 없습니다.", e);
        }
    }

    private String normalizeNickname(AuthProvider provider, String nickname) {
        String value = StringUtils.hasText(nickname)
                ? nickname.trim()
                : providerLabel(provider) + " 사용자";

        if (value.length() > MAX_NICKNAME_LENGTH) {
            return value.substring(0, MAX_NICKNAME_LENGTH);
        }
        return value;
    }

    private String providerLabel(AuthProvider provider) {
        return switch (provider) {
            case KAKAO -> "카카오";
            case GOOGLE -> "구글";
            case LOCAL -> throw new IllegalArgumentException("소셜 로그인 provider가 유효하지 않습니다.");
        };
    }

    private SocialLoginResponseDto createLoginResponse(User user, boolean newUser) {
        return new SocialLoginResponseDto(
                jwtProvider.createToken(user.getEmail()),
                "Bearer",
                newUser
        );
    }
}
