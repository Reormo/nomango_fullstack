package com.nomango.nomango.service;

import com.nomango.nomango.dto.SignupRequestDto;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SignupServiceTest {

    @Test
    void 회원가입은_이메일을_정규화하고_인증상태를_소모한다() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        EmailService emailService = mock(EmailService.class);
        SignupService signupService = new SignupService(userRepository, passwordEncoder, emailService);

        SignupRequestDto request = new SignupRequestDto();
        ReflectionTestUtils.setField(request, "email", "  Test@Example.COM  ");
        ReflectionTestUtils.setField(request, "password", "StrongPass!1");
        ReflectionTestUtils.setField(request, "nickname", "tester");

        when(emailService.isEmailVerified("test@example.com")).thenReturn(true);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass!1")).thenReturn("encoded-password");

        signupService.signup(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getEmail()).isEqualTo("test@example.com");
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("encoded-password");
        verify(emailService).consumeVerification("test@example.com");
    }
}
