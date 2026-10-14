package com.nomango.nomango.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailService {

    static final Duration AUTH_CODE_TTL = Duration.ofMinutes(5);
    static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
    static final Duration VERIFIED_TTL = Duration.ofMinutes(10);
    static final int MAX_VERIFY_ATTEMPTS = 5;

    private final JavaMailSender mailSender;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    private final ConcurrentHashMap<String, AuthChallenge> authCodeStorage = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Instant> verifiedEmails = new ConcurrentHashMap<>();

    @Autowired
    public EmailService(JavaMailSender mailSender) {
        this(mailSender, Clock.systemUTC());
    }

    EmailService(JavaMailSender mailSender, Clock clock) {
        this.mailSender = mailSender;
        this.clock = clock;
    }

    public void sendAuthCode(String email) {
        String normalizedEmail = normalizeEmail(email);
        Instant now = clock.instant();

        AuthChallenge existing = authCodeStorage.get(normalizedEmail);
        if (existing != null && now.isBefore(existing.resendAllowedAt())) {
            long remainingSeconds = Math.max(1, Duration.between(now, existing.resendAllowedAt()).getSeconds());
            throw new IllegalArgumentException("인증번호는 " + remainingSeconds + "초 후 다시 요청할 수 있습니다.");
        }

        String authCode = generateAuthCode();
        authCodeStorage.put(normalizedEmail, new AuthChallenge(
                authCode,
                now.plus(AUTH_CODE_TTL),
                now.plus(RESEND_COOLDOWN),
                0
        ));
        verifiedEmails.remove(normalizedEmail);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(normalizedEmail);
        message.setSubject("[NomanGo] 이메일 인증번호");
        message.setText(
                "NomanGo 이메일 인증번호입니다.\n\n" +
                        "인증번호: " + authCode + "\n\n" +
                        "인증번호는 5분 동안 유효합니다.\n" +
                        "이메일 인증 화면에서 위 인증번호를 입력해주세요."
        );

        mailSender.send(message);
    }

    private String generateAuthCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }

    public boolean verifyCode(String email, String inputCode) {
        String normalizedEmail = normalizeEmail(email);
        Instant now = clock.instant();
        AuthChallenge challenge = authCodeStorage.get(normalizedEmail);

        if (challenge == null) {
            return false;
        }

        if (!now.isBefore(challenge.expiresAt())) {
            authCodeStorage.remove(normalizedEmail, challenge);
            throw new IllegalArgumentException("인증번호가 만료되었습니다. 인증번호를 다시 요청해주세요.");
        }

        if (challenge.failedAttempts() >= MAX_VERIFY_ATTEMPTS) {
            authCodeStorage.remove(normalizedEmail, challenge);
            throw new IllegalArgumentException("인증 시도 횟수를 초과했습니다. 인증번호를 다시 요청해주세요.");
        }

        if (challenge.code().equals(inputCode)) {
            authCodeStorage.remove(normalizedEmail, challenge);
            verifiedEmails.put(normalizedEmail, now.plus(VERIFIED_TTL));
            return true;
        }

        int nextAttempts = challenge.failedAttempts() + 1;
        if (nextAttempts >= MAX_VERIFY_ATTEMPTS) {
            authCodeStorage.remove(normalizedEmail, challenge);
            throw new IllegalArgumentException("인증 시도 횟수를 초과했습니다. 인증번호를 다시 요청해주세요.");
        }

        authCodeStorage.replace(normalizedEmail, challenge, challenge.withFailedAttempts(nextAttempts));
        return false;
    }

    public boolean isEmailVerified(String email) {
        String normalizedEmail = normalizeEmail(email);
        Instant verifiedUntil = verifiedEmails.get(normalizedEmail);
        if (verifiedUntil == null) {
            return false;
        }

        if (!clock.instant().isBefore(verifiedUntil)) {
            verifiedEmails.remove(normalizedEmail, verifiedUntil);
            return false;
        }

        return true;
    }

    public void consumeVerification(String email) {
        verifiedEmails.remove(normalizeEmail(email));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("이메일을 입력해주세요.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private record AuthChallenge(
            String code,
            Instant expiresAt,
            Instant resendAllowedAt,
            int failedAttempts
    ) {
        AuthChallenge withFailedAttempts(int attempts) {
            return new AuthChallenge(code, expiresAt, resendAllowedAt, attempts);
        }
    }
}
