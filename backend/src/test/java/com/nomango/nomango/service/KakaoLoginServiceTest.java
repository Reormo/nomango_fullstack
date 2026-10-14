package com.nomango.nomango.service;

import com.nomango.nomango.dto.OAuthAuthorizeResponseDto;
import com.nomango.nomango.dto.OAuthLoginRequestDto;
import com.nomango.nomango.dto.SocialLoginResponseDto;
import com.nomango.nomango.entity.AuthProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KakaoLoginServiceTest {

    @Mock
    private KakaoOAuthClient kakaoOAuthClient;
    @Mock
    private OAuthStateService stateService;
    @Mock
    private SocialLoginUserService socialLoginUserService;

    private KakaoLoginService kakaoLoginService;

    @BeforeEach
    void setUp() {
        kakaoLoginService = new KakaoLoginService(
                kakaoOAuthClient,
                stateService,
                socialLoginUserService
        );
    }

    @Test
    void 인가_URL과_Kakao_state를_발급한다() {
        when(stateService.issueState(AuthProvider.KAKAO)).thenReturn("state-123");
        when(kakaoOAuthClient.buildAuthorizationUrl("state-123"))
                .thenReturn("https://kauth.kakao.com/oauth/authorize?state=state-123");

        OAuthAuthorizeResponseDto response = kakaoLoginService.getAuthorizationInfo();

        assertThat(response.getState()).isEqualTo("state-123");
        assertThat(response.getAuthorizationUrl()).contains("kauth.kakao.com");
    }

    @Test
    void 검증된_카카오_이메일을_공통_소셜_사용자_서비스에_전달한다() {
        OAuthLoginRequestDto request = new OAuthLoginRequestDto("code", "state");
        SocialLoginResponseDto expected = new SocialLoginResponseDto("noman-jwt", "Bearer", true);
        when(kakaoOAuthClient.exchangeCodeForAccessToken("code")).thenReturn("kakao-token");
        when(kakaoOAuthClient.getUserProfile("kakao-token"))
                .thenReturn(new KakaoOAuthClient.KakaoProfile(
                        "77777", "member@example.com", true, true, "카카오회원"));
        when(socialLoginUserService.loginOrCreate(
                AuthProvider.KAKAO, "77777", "member@example.com", "카카오회원"))
                .thenReturn(expected);

        SocialLoginResponseDto response = kakaoLoginService.login(request);

        verify(stateService).validateAndConsume(AuthProvider.KAKAO, "state");
        assertThat(response).isSameAs(expected);
    }

    @Test
    void 미검증_카카오_이메일은_사용하지_않는다() {
        OAuthLoginRequestDto request = new OAuthLoginRequestDto("code", "state");
        when(kakaoOAuthClient.exchangeCodeForAccessToken("code")).thenReturn("kakao-token");
        when(kakaoOAuthClient.getUserProfile("kakao-token"))
                .thenReturn(new KakaoOAuthClient.KakaoProfile(
                        "55555", "member@example.com", true, false, "회원"));

        kakaoLoginService.login(request);

        verify(socialLoginUserService).loginOrCreate(
                AuthProvider.KAKAO, "55555", null, "회원");
    }

    @Test
    void state_검증에_실패하면_카카오_API를_호출하지_않는다() {
        OAuthLoginRequestDto request = new OAuthLoginRequestDto("code", "bad-state");
        doThrow(new IllegalArgumentException("invalid state"))
                .when(stateService).validateAndConsume(AuthProvider.KAKAO, "bad-state");

        assertThatThrownBy(() -> kakaoLoginService.login(request))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(kakaoOAuthClient, socialLoginUserService);
    }
}
