package com.nomango.nomango.service;

import com.nomango.nomango.entity.AuthProvider;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OAuthStateService {

    private static final Duration DEFAULT_STATE_TTL = Duration.ofMinutes(10);

    private final SecureRandom secureRandom;
    private final Clock clock;
    private final Duration stateTtl;
    private final Map<String, IssuedState> issuedStates = new ConcurrentHashMap<>();

    public OAuthStateService() {
        this(new SecureRandom(), Clock.systemUTC(), DEFAULT_STATE_TTL);
    }

    OAuthStateService(SecureRandom secureRandom, Clock clock, Duration stateTtl) {
        this.secureRandom = secureRandom;
        this.clock = clock;
        this.stateTtl = stateTtl;
    }

    public String issueState(AuthProvider provider) {
        validateProvider(provider);
        cleanupExpired();

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        issuedStates.put(state, new IssuedState(provider, clock.instant().plus(stateTtl)));
        return state;
    }

    public void validateAndConsume(AuthProvider provider, String state) {
        validateProvider(provider);
        if (state == null || state.isBlank()) {
            throw new IllegalArgumentException("OAuth 로그인 state가 없습니다.");
        }

        IssuedState issuedState = issuedStates.remove(state);
        if (issuedState == null
                || issuedState.provider() != provider
                || !issuedState.expiresAt().isAfter(clock.instant())) {
            throw new IllegalArgumentException("OAuth 로그인 요청이 만료되었거나 유효하지 않습니다.");
        }
    }

    private void cleanupExpired() {
        Instant now = clock.instant();
        issuedStates.entrySet().removeIf(entry -> !entry.getValue().expiresAt().isAfter(now));
    }

    private void validateProvider(AuthProvider provider) {
        if (provider == null || provider == AuthProvider.LOCAL) {
            throw new IllegalArgumentException("소셜 로그인 provider가 유효하지 않습니다.");
        }
    }

    private record IssuedState(AuthProvider provider, Instant expiresAt) {
    }
}
