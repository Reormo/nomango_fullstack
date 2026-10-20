package com.nomango.nomango.service;

import com.nomango.nomango.entity.AuthProvider;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PasswordChangeServiceTest {
    private UserRepository users;
    private PasswordEncoder encoder;
    private PasswordChangeService service;

    @BeforeEach
    void init() {
        users = mock(UserRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new PasswordChangeService(users, encoder);
    }

    @Test
    void local_user_must_provide_current_password_and_valid_new_password() {
        User user = User.builder().email("owner@example.com").password("stored").nickname("회원").build();
        when(users.findByEmail("owner@example.com")).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () ->
                service.changePassword("owner@example.com", "wrong", "NewPassword!1"));
        assertEquals("stored", user.getPassword());

        when(encoder.matches("old", "stored")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () ->
                service.changePassword("owner@example.com", "old", "too-short"));
        assertEquals("stored", user.getPassword());

        when(encoder.matches("NewPassword!1", "stored")).thenReturn(false);
        when(encoder.encode("NewPassword!1")).thenReturn("new-encoded");
        service.changePassword("owner@example.com", "old", "NewPassword!1");
        assertEquals("new-encoded", user.getPassword());
    }

    @Test
    void social_accounts_cannot_gain_local_password() {
        User social = User.builder().email("kakao@example.com").password("random")
                .nickname("회원").provider(AuthProvider.KAKAO).providerId("123").build();
        when(users.findByEmail("kakao@example.com")).thenReturn(Optional.of(social));
        assertThrows(IllegalArgumentException.class, () ->
                service.changePassword("kakao@example.com", "old", "NewPassword!1"));
        verifyNoInteractions(encoder);
    }

    @Test
    void anonymous_change_never_looks_up_an_account() {
        assertThrows(IllegalArgumentException.class, () ->
                service.changePassword(null, "old", "NewPassword!1"));
        verifyNoInteractions(users, encoder);
    }
}
