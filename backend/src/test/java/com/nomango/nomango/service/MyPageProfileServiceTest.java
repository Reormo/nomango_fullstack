package com.nomango.nomango.service;

import com.nomango.nomango.dto.MyPageProfileDto;
import com.nomango.nomango.entity.AuthProvider;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MyPageProfileServiceTest {

    @Mock
    private UserRepository userRepository;

    private MyPageProfileService service;

    @BeforeEach
    void setUp() {
        service = new MyPageProfileService(userRepository);
    }

    @Test
    void 카카오_내부_이메일은_마이페이지에서_노출하지_않는다() {
        String internalEmail = "kakao_5135174968@nomango.local";
        User user = User.builder()
                .email(internalEmail)
                .password("unused")
                .nickname("또치")
                .provider(AuthProvider.KAKAO)
                .providerId("5135174968")
                .build();
        when(userRepository.findByEmail(internalEmail)).thenReturn(Optional.of(user));

        MyPageProfileDto profile = service.getMyProfile(internalEmail);

        assertThat(profile.getNickname()).isEqualTo("또치");
        assertThat(profile.getEmail()).isNull();
        assertThat(profile.isEmailAvailable()).isFalse();
        assertThat(profile.getProvider()).isEqualTo(AuthProvider.KAKAO);
    }

    @Test
    void 실제_이메일이_있는_사용자는_마이페이지에_이메일을_반환한다() {
        String email = "member@example.com";
        User user = User.builder()
                .email(email)
                .password("unused")
                .nickname("노망고")
                .provider(AuthProvider.LOCAL)
                .build();
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        MyPageProfileDto profile = service.getMyProfile(email);

        assertThat(profile.getNickname()).isEqualTo("노망고");
        assertThat(profile.getEmail()).isEqualTo(email);
        assertThat(profile.isEmailAvailable()).isTrue();
        assertThat(profile.getProvider()).isEqualTo(AuthProvider.LOCAL);
    }

    @Test
    void 존재하지_않는_사용자_프로필은_조회할_수_없다() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMyProfile("missing@example.com"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("사용자를 찾을 수 없습니다");
    }

    @Test
    void 닉네임은_서버에서_인증한_사용자에게만_수정된다() {
        String email = "member@example.com";
        User user = User.builder().email(email).password("hashed")
                .nickname("기존닉네임").provider(AuthProvider.LOCAL).build();
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        MyPageProfileDto updated = service.updateNickname(email, " 새로운닉 ");
        assertThat(updated.getNickname()).isEqualTo("새로운닉");
        assertThat(user.getNickname()).isEqualTo("새로운닉");
    }

    @Test
    void 유효하지_않은_닉네임은_사용자를_변경하지_않는다() {
        User user = User.builder().email("member@example.com").password("hashed")
                .nickname("이전이름").provider(AuthProvider.LOCAL).build();
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(user));
        assertThatThrownBy(() -> service.updateNickname("member@example.com", "x"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(user.getNickname()).isEqualTo("이전이름");
    }
}
