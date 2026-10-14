package com.nomango.nomango.service;

import com.nomango.nomango.dto.PasswordResetRequestDto;
import com.nomango.nomango.entity.AuthProvider;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PasswordResetServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private EmailService emailService;
    private PasswordResetService passwordResetService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        emailService = mock(EmailService.class);
        passwordResetService = new PasswordResetService(userRepository, passwordEncoder, emailService);
    }

    @Test
    void 이메일_인증_후_로컬_계정의_비밀번호를_변경한다() {
        PasswordResetRequestDto request = request(" Test@Example.com ", "NewPassword!1");
        User user = User.builder()
                .email("test@example.com")
                .password("old-encoded-password")
                .nickname("테스터")
                .build();

        when(emailService.isEmailVerified("test@example.com")).thenReturn(true);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("NewPassword!1")).thenReturn("new-encoded-password");

        passwordResetService.resetPassword(request);

        assertThat(user.getPassword()).isEqualTo("new-encoded-password");
        verify(emailService).consumeVerification("test@example.com");
    }

    @Test
    void 이메일_인증을_하지_않으면_비밀번호를_변경할_수_없다() {
        PasswordResetRequestDto request = request("test@example.com", "NewPassword!1");
        when(emailService.isEmailVerified("test@example.com")).thenReturn(false);

        assertThatThrownBy(() -> passwordResetService.resetPassword(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("이메일 인증");

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void 가입되지_않은_이메일은_비밀번호를_변경할_수_없다() {
        PasswordResetRequestDto request = request("test@example.com", "NewPassword!1");
        when(emailService.isEmailVerified("test@example.com")).thenReturn(true);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passwordResetService.resetPassword(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("사용자");

        verify(emailService, never()).consumeVerification(anyString());
    }

    @Test
    void 비밀번호_정책에_맞지_않으면_변경하지_않는다() {
        PasswordResetRequestDto request = request("test@example.com", "short");
        User user = User.builder()
                .email("test@example.com")
                .password("old-encoded-password")
                .nickname("테스터")
                .build();

        when(emailService.isEmailVerified("test@example.com")).thenReturn(true);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> passwordResetService.resetPassword(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("10자리 이상");

        assertThat(user.getPassword()).isEqualTo("old-encoded-password");
        verify(passwordEncoder, never()).encode(anyString());
        verify(emailService, never()).consumeVerification(anyString());
    }

    @Test
    void 소셜_로그인_계정은_로컬_비밀번호를_재설정하지_않는다() {
        PasswordResetRequestDto request = request("social@example.com", "NewPassword!1");
        User user = User.builder()
                .email("social@example.com")
                .password("random-password")
                .nickname("소셜사용자")
                .provider(AuthProvider.GOOGLE)
                .providerId("google-user-id")
                .build();

        when(emailService.isEmailVerified("social@example.com")).thenReturn(true);
        when(userRepository.findByEmail("social@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> passwordResetService.resetPassword(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("소셜 로그인");

        verify(passwordEncoder, never()).encode(anyString());
        verify(emailService, never()).consumeVerification(anyString());
    }

    private PasswordResetRequestDto request(String email, String newPassword) {
        PasswordResetRequestDto request = new PasswordResetRequestDto();
        ReflectionTestUtils.setField(request, "email", email);
        ReflectionTestUtils.setField(request, "newPassword", newPassword);
        return request;
    }
}
