package com.nomango.nomango.controller;

import com.nomango.nomango.dto.OAuthAuthorizeResponseDto;
import com.nomango.nomango.dto.OAuthLoginRequestDto;
import com.nomango.nomango.dto.SocialLoginResponseDto;
import com.nomango.nomango.exception.OAuthConfigurationException;
import com.nomango.nomango.service.GoogleLoginService;
import com.nomango.nomango.service.KakaoLoginService;
import com.nomango.nomango.service.LoginService;
import com.nomango.nomango.service.PasswordResetService;
import com.nomango.nomango.service.SignupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private SignupService signupService;
    @Mock
    private LoginService loginService;
    @Mock
    private KakaoLoginService kakaoLoginService;
    @Mock
    private GoogleLoginService googleLoginService;
    @Mock
    private PasswordResetService passwordResetService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AuthController controller = new AuthController(
                signupService,
                loginService,
                kakaoLoginService,
                googleLoginService,
                passwordResetService
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 이메일_인증_후_비밀번호를_재설정한다() throws Exception {
        mockMvc.perform(patch("/api/auth/password/reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"test@example.com\",\"newPassword\":\"NewPassword!1\"}"))
                .andExpect(status().isOk());

        verify(passwordResetService).resetPassword(argThat(request ->
                request != null
                        && "test@example.com".equals(request.getEmail())
                        && "NewPassword!1".equals(request.getNewPassword())));
    }

    @Test
    void Google_인가_정보를_반환한다() throws Exception {
        when(googleLoginService.getAuthorizationInfo())
                .thenReturn(new OAuthAuthorizeResponseDto("https://accounts.google.com/auth", "state-123"));

        mockMvc.perform(get("/api/auth/google/authorize"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorizationUrl").value("https://accounts.google.com/auth"))
                .andExpect(jsonPath("$.state").value("state-123"));
    }

    @Test
    void Google_설정_누락은_403이_아닌_503을_반환한다() throws Exception {
        when(googleLoginService.getAuthorizationInfo())
                .thenThrow(new OAuthConfigurationException("sensitive configuration detail"));

        mockMvc.perform(get("/api/auth/google/authorize"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message")
                        .value("소셜 로그인 서비스 설정이 완료되지 않았습니다."));
    }

    @Test
    void Google_인가_코드와_state로_로그인한다() throws Exception {
        when(googleLoginService.login(argThat(request ->
                request != null
                        && "authorization-code".equals(request.getCode())
                        && "state-123".equals(request.getState()))))
                .thenReturn(new SocialLoginResponseDto("noman-jwt", "Bearer", false));

        mockMvc.perform(post("/api/auth/google/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"authorization-code\",\"state\":\"state-123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("noman-jwt"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.newUser").value(false));
    }
}
