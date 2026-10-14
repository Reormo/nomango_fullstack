package com.nomango.nomango.service;

import com.nomango.nomango.entity.AuthProvider;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OAuthStateServiceTest {

    @Test
    void 발급한_state는_한번만_사용할_수_있다() {
        OAuthStateService service = new OAuthStateService();
        String state = service.issueState(AuthProvider.KAKAO);

        assertThat(state).isNotBlank();
        service.validateAndConsume(AuthProvider.KAKAO, state);

        assertThatThrownBy(() -> service.validateAndConsume(AuthProvider.KAKAO, state))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("유효하지 않습니다");
    }

    @Test
    void 다른_provider에서_발급한_state는_거부하고_소비한다() {
        OAuthStateService service = new OAuthStateService();
        String state = service.issueState(AuthProvider.KAKAO);

        assertThatThrownBy(() -> service.validateAndConsume(AuthProvider.GOOGLE, state))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.validateAndConsume(AuthProvider.KAKAO, state))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 만료된_state는_거부한다() {
        OAuthStateService service = new OAuthStateService(
                new SecureRandom(), Clock.systemUTC(), Duration.ZERO);
        String state = service.issueState(AuthProvider.GOOGLE);

        assertThatThrownBy(() -> service.validateAndConsume(AuthProvider.GOOGLE, state))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("만료되었거나");
    }

    @Test
    void local_provider에는_state를_발급하지_않는다() {
        OAuthStateService service = new OAuthStateService();

        assertThatThrownBy(() -> service.issueState(AuthProvider.LOCAL))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
