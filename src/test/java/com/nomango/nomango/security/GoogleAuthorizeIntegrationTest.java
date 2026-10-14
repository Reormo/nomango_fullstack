package com.nomango.nomango.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nomango.nomango.controller.AuthController;
import com.nomango.nomango.controller.GlobalExceptionHandler;
import com.nomango.nomango.repository.UserRepository;
import com.nomango.nomango.service.GoogleLoginService;
import com.nomango.nomango.service.GoogleOAuthClient;
import com.nomango.nomango.service.KakaoLoginService;
import com.nomango.nomango.service.LoginService;
import com.nomango.nomango.service.OAuthStateService;
import com.nomango.nomango.service.PasswordResetService;
import com.nomango.nomango.service.SignupService;
import com.nomango.nomango.service.SocialLoginUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.util.UriComponentsBuilder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = GoogleAuthorizeIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "app.cors.allowed-origins=http://localhost:3000",
                "oauth.google.client-id=test-client-id",
                "oauth.google.client-secret=test-client-secret",
                "oauth.google.redirect-uri=http://localhost:3000/oauth/google/callback"
        }
)
class GoogleAuthorizeIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JwtProvider jwtProvider;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private SignupService signupService;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @MockitoBean
    private LoginService loginService;

    @MockitoBean
    private KakaoLoginService kakaoLoginService;

    @MockitoBean
    private SocialLoginUserService socialLoginUserService;

    @Test
    void 정상_설정에서는_비로그인_인가_요청이_URL과_state를_반환한다() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/auth/google/authorize",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        JsonNode body = objectMapper.readTree(response.getBody());
        String authorizationUrl = body.path("authorizationUrl").asText();
        String state = body.path("state").asText();

        assertThat(state).isNotBlank();
        assertThat(UriComponentsBuilder.fromUriString(authorizationUrl).build().getQueryParams())
                .containsEntry("client_id", java.util.List.of("test-client-id"))
                .containsEntry("redirect_uri", java.util.List.of(
                        "http://localhost:3000/oauth/google/callback"
                ))
                .containsEntry("state", java.util.List.of(state))
                .doesNotContainKey("client_secret");
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            JpaRepositoriesAutoConfiguration.class
    })
    @Import({
            SecurityConfig.class,
            AuthController.class,
            GlobalExceptionHandler.class,
            GoogleLoginService.class,
            GoogleOAuthClient.class,
            OAuthStateService.class
    })
    static class TestApplication {
    }
}
