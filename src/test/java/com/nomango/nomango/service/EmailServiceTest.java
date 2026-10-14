package com.nomango.nomango.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class EmailServiceTest {

    private JavaMailSender mailSender;
    private MutableClock clock;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        clock = new MutableClock(Instant.parse("2026-09-05T00:00:00Z"), ZoneOffset.UTC);
        emailService = new EmailService(mailSender, clock);
    }

    @Test
    void Spring은_메일_발송_생성자로_EmailService를_생성한다() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(JavaMailSender.class, () -> mailSender);
            context.register(EmailService.class);

            context.refresh();

            assertThat(context.getBean(EmailService.class)).isNotNull();
        }
    }

    @Test
    void 인증번호는_6자리이며_60초_이내_재전송을_막는다() {
        emailService.sendAuthCode("Test@Example.com");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertThat(message.getTo()).containsExactly("test@example.com");
        assertThat(extractCode(message.getText())).matches("\\d{6}");

        assertThatThrownBy(() -> emailService.sendAuthCode("test@example.com"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("다시 요청");
    }

    @Test
    void 인증번호는_5분이_지나면_만료된다() {
        String code = sendAndExtractCode("test@example.com");
        clock.advance(Duration.ofMinutes(5));

        assertThatThrownBy(() -> emailService.verifyCode("test@example.com", code))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("만료");
        assertThat(emailService.isEmailVerified("test@example.com")).isFalse();
    }

    @Test
    void 인증번호를_5회_틀리면_다시_요청해야_한다() {
        sendAndExtractCode("test@example.com");

        for (int i = 0; i < 4; i++) {
            assertThat(emailService.verifyCode("test@example.com", "999999")).isFalse();
        }

        assertThatThrownBy(() -> emailService.verifyCode("test@example.com", "999999"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("횟수를 초과");

        assertThat(emailService.verifyCode("test@example.com", "999999")).isFalse();
    }

    @Test
    void 인증_성공_상태는_10분_동안만_유효하다() {
        String code = sendAndExtractCode("test@example.com");

        assertThat(emailService.verifyCode("test@example.com", code)).isTrue();
        assertThat(emailService.isEmailVerified("TEST@example.com")).isTrue();

        clock.advance(Duration.ofMinutes(10));
        assertThat(emailService.isEmailVerified("test@example.com")).isFalse();
    }

    @Test
    void 인증_상태는_회원가입에_사용한_뒤_제거할_수_있다() {
        String code = sendAndExtractCode("test@example.com");
        assertThat(emailService.verifyCode("test@example.com", code)).isTrue();

        emailService.consumeVerification("test@example.com");

        assertThat(emailService.isEmailVerified("test@example.com")).isFalse();
    }

    private String sendAndExtractCode(String email) {
        emailService.sendAuthCode(email);
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        return extractCode(captor.getValue().getText());
    }

    private String extractCode(String text) {
        return text.lines()
                .filter(line -> line.startsWith("인증번호: "))
                .map(line -> line.substring("인증번호: ".length()))
                .findFirst()
                .orElseThrow();
    }

    private static class MutableClock extends Clock {
        private Instant instant;
        private final ZoneId zone;

        MutableClock(Instant instant, ZoneId zone) {
            this.instant = instant;
            this.zone = zone;
        }

        void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new MutableClock(instant, zone);
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
