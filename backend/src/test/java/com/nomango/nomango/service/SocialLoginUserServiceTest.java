package com.nomango.nomango.service;

import com.nomango.nomango.dto.SocialLoginResponseDto;
import com.nomango.nomango.entity.AuthProvider;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import com.nomango.nomango.security.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SocialLoginUserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private JwtProvider jwtProvider;
    @Mock
    private PasswordEncoder passwordEncoder;

    private SocialLoginUserService service;

    @BeforeEach
    void setUp() {
        service = new SocialLoginUserService(userRepository, jwtProvider, passwordEncoder);
    }

    @Test
    void 기존_소셜_사용자는_provider와_providerId로_로그인한다() {
        User user = socialUser(AuthProvider.GOOGLE, "google-123", "member@example.com");
        when(userRepository.findByProviderAndProviderId(AuthProvider.GOOGLE, "google-123"))
                .thenReturn(Optional.of(user));
        when(jwtProvider.createToken("member@example.com")).thenReturn("noman-jwt");

        SocialLoginResponseDto response = service.loginOrCreate(
                AuthProvider.GOOGLE, "google-123", "ignored@example.com", "회원");

        assertThat(response.getToken()).isEqualTo("noman-jwt");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.isNewUser()).isFalse();
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void 기존_카카오_사용자는_재로그인해도_서비스_닉네임을_유지한다() {
        User user = User.builder()
                .email("kakao_5135174968@nomango.local")
                .password("unused")
                .nickname("kakao_5135174968")
                .provider(AuthProvider.KAKAO)
                .providerId("5135174968")
                .build();
        when(userRepository.findByProviderAndProviderId(AuthProvider.KAKAO, "5135174968"))
                .thenReturn(Optional.of(user));
        when(jwtProvider.createToken("kakao_5135174968@nomango.local")).thenReturn("noman-jwt");

        SocialLoginResponseDto response = service.loginOrCreate(
                AuthProvider.KAKAO, "5135174968", null, "또치");

        assertThat(user.getNickname()).isEqualTo("kakao_5135174968");
        assertThat(response.isNewUser()).isFalse();
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void 기존_소셜_사용자에게_닉네임이_오지_않으면_저장된_닉네임을_유지한다() {
        User user = socialUser(AuthProvider.KAKAO, "kakao-123", "kakao_123@nomango.local");
        user.changeNickname("또치");
        when(userRepository.findByProviderAndProviderId(AuthProvider.KAKAO, "kakao-123"))
                .thenReturn(Optional.of(user));

        service.loginOrCreate(AuthProvider.KAKAO, "kakao-123", null, null);

        assertThat(user.getNickname()).isEqualTo("또치");
    }

    @Test
    void 신규_카카오_사용자에게_닉네임이_없으면_기본_표시명을_사용한다() {
        when(userRepository.findByProviderAndProviderId(AuthProvider.KAKAO, "99999"))
                .thenReturn(Optional.empty());
        when(userRepository.existsByEmail("kakao_99999@nomango.local")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-random-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.loginOrCreate(AuthProvider.KAKAO, "99999", null, null);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getNickname()).isEqualTo("카카오 사용자");
    }

    @Test
    void 신규_Google_사용자는_검증된_이메일을_정규화해_가입한다() {
        when(userRepository.findByProviderAndProviderId(AuthProvider.GOOGLE, "google-777"))
                .thenReturn(Optional.empty());
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-random-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtProvider.createToken("newuser@example.com")).thenReturn("noman-jwt");

        SocialLoginResponseDto response = service.loginOrCreate(
                AuthProvider.GOOGLE,
                "google-777",
                "  NewUser@Example.COM ",
                "Google 회원"
        );

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getEmail()).isEqualTo("newuser@example.com");
        assertThat(saved.getProvider()).isEqualTo(AuthProvider.GOOGLE);
        assertThat(saved.getProviderId()).isEqualTo("google-777");
        assertThat(saved.getPassword()).isEqualTo("encoded-random-password");
        assertThat(response.isNewUser()).isTrue();
    }

    @Test
    void 이메일이_없으면_providerId로_내부_이메일을_만든다() {
        when(userRepository.findByProviderAndProviderId(AuthProvider.KAKAO, "99999"))
                .thenReturn(Optional.empty());
        when(userRepository.existsByEmail("kakao_99999@nomango.local")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-random-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtProvider.createToken("kakao_99999@nomango.local")).thenReturn("noman-jwt");

        service.loginOrCreate(AuthProvider.KAKAO, "99999", null, "카카오회원");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("kakao_99999@nomango.local");
    }

    @Test
    void 매우_긴_providerId의_내부_이메일은_안전한_길이의_해시를_사용한다() {
        String providerId = "x".repeat(255);
        when(userRepository.findByProviderAndProviderId(AuthProvider.GOOGLE, providerId))
                .thenReturn(Optional.empty());
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-random-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.loginOrCreate(AuthProvider.GOOGLE, providerId, null, null);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail())
                .startsWith("google_")
                .endsWith("@nomango.local")
                .hasSizeLessThanOrEqualTo(255);
    }

    @Test
    void 같은_실제_이메일의_기존_계정은_자동_병합하지_않는다() {
        when(userRepository.findByProviderAndProviderId(AuthProvider.GOOGLE, "google-888"))
                .thenReturn(Optional.empty());
        when(userRepository.existsByEmail("member@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.loginOrCreate(
                AuthProvider.GOOGLE, "google-888", "member@example.com", "회원"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("이미 같은 이메일");

        verify(userRepository, never()).save(any());
    }

    @Test
    void providerId가_없으면_사용자를_조회하거나_생성하지_않는다() {
        assertThatThrownBy(() -> service.loginOrCreate(
                AuthProvider.GOOGLE, " ", "member@example.com", "회원"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("회원번호");

        verifyNoInteractions(userRepository, jwtProvider, passwordEncoder);
    }

    private User socialUser(AuthProvider provider, String providerId, String email) {
        return User.builder()
                .email(email)
                .password("unused")
                .nickname("회원")
                .provider(provider)
                .providerId(providerId)
                .build();
    }
}
