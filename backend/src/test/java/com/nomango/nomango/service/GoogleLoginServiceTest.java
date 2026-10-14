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
class GoogleLoginServiceTest {

    @Mock
    private GoogleOAuthClient googleOAuthClient;
    @Mock
    private OAuthStateService stateService;
    @Mock
    private SocialLoginUserService socialLoginUserService;

    private GoogleLoginService googleLoginService;

    @BeforeEach
    void setUp() {
        googleLoginService = new GoogleLoginService(
                googleOAuthClient,
                stateService,
                socialLoginUserService
        );
    }

    @Test
    void 인가_URL과_Google_state를_발급한다() {
        when(stateService.issueState(AuthProvider.GOOGLE)).thenReturn("state-123");
        when(googleOAuthClient.buildAuthorizationUrl("state-123"))
                .thenReturn("https://accounts.google.com/o/oauth2/v2/auth?state=state-123");

        OAuthAuthorizeResponseDto response = googleLoginService.getAuthorizationInfo();

        assertThat(response.getState()).isEqualTo("state-123");
        assertThat(response.getAuthorizationUrl()).contains("accounts.google.com");
    }

    @Test
    void 검증된_Google_이메일로_소셜_로그인을_완료한다() {
        OAuthLoginRequestDto request = new OAuthLoginRequestDto("code", "state");
        SocialLoginResponseDto expected = new SocialLoginResponseDto("noman-jwt", "Bearer", true);
        when(googleOAuthClient.exchangeCodeForAccessToken("code")).thenReturn("google-token");
        when(googleOAuthClient.getUserProfile("google-token"))
                .thenReturn(new GoogleOAuthClient.GoogleProfile(
                        "google-123", "member@example.com", true, "Google 회원"));
        when(socialLoginUserService.loginOrCreate(
                AuthProvider.GOOGLE, "google-123", "member@example.com", "Google 회원"))
                .thenReturn(expected);

        SocialLoginResponseDto response = googleLoginService.login(request);

        verify(stateService).validateAndConsume(AuthProvider.GOOGLE, "state");
        assertThat(response).isSameAs(expected);
    }

    @Test
    void 미검증_Google_이메일은_사용하지_않는다() {
        OAuthLoginRequestDto request = new OAuthLoginRequestDto("code", "state");
        when(googleOAuthClient.exchangeCodeForAccessToken("code")).thenReturn("google-token");
        when(googleOAuthClient.getUserProfile("google-token"))
                .thenReturn(new GoogleOAuthClient.GoogleProfile(
                        "google-456", "member@example.com", false, "회원"));

        googleLoginService.login(request);

        verify(socialLoginUserService).loginOrCreate(
                AuthProvider.GOOGLE, "google-456", null, "회원");
    }

    @Test
    void state_검증에_실패하면_Google_API를_호출하지_않는다() {
        OAuthLoginRequestDto request = new OAuthLoginRequestDto("code", "bad-state");
        doThrow(new IllegalArgumentException("invalid state"))
                .when(stateService).validateAndConsume(AuthProvider.GOOGLE, "bad-state");

        assertThatThrownBy(() -> googleLoginService.login(request))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(googleOAuthClient, socialLoginUserService);
    }
}
