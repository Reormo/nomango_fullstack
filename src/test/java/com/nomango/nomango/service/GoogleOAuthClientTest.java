package com.nomango.nomango.service;

import com.nomango.nomango.exception.OAuthConfigurationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GoogleOAuthClientTest {

    private static final String REDIRECT_URI = "http://localhost:3000/oauth/google/callback";

    @Test
    void authorizationUrl은_OpenID_profile_email_scope와_state를_포함한다() {
        GoogleOAuthClient client = new GoogleOAuthClient(
                RestClient.builder(), "test-client-id", "", REDIRECT_URI);

        var uri = UriComponentsBuilder.fromUriString(
                client.buildAuthorizationUrl("test-state")).build();

        assertThat(uri.getScheme()).isEqualTo("https");
        assertThat(uri.getHost()).isEqualTo("accounts.google.com");
        assertThat(uri.getPath()).isEqualTo("/o/oauth2/v2/auth");
        assertThat(uri.getQueryParams().getFirst("response_type")).isEqualTo("code");
        assertThat(uri.getQueryParams().getFirst("client_id")).isEqualTo("test-client-id");
        assertThat(uri.getQueryParams().getFirst("redirect_uri")).isEqualTo(REDIRECT_URI);
        assertThat(uri.getQueryParams().getFirst("scope")).isEqualTo("openid%20profile%20email");
        assertThat(uri.getQueryParams().getFirst("state")).isEqualTo("test-state");
        assertThat(uri.getQueryParams()).doesNotContainKey("client_secret");
    }

    @Test
    void 필수_설정이_없으면_전용_예외를_던진다() {
        GoogleOAuthClient client = new GoogleOAuthClient(
                RestClient.builder(), "", "", "");

        assertThatThrownBy(() -> client.buildAuthorizationUrl("test-state"))
                .isInstanceOf(OAuthConfigurationException.class)
                .hasMessage("Google OAuth configuration is incomplete")
                .hasMessageNotContaining("client-secret");
    }

    @Test
    void 인가_코드를_액세스_토큰으로_교환한다() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GoogleOAuthClient client = new GoogleOAuthClient(
                builder, "test-client-id", "test-client-secret", REDIRECT_URI);

        server.expect(once(), requestTo("https://oauth2.googleapis.com/token"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().string(containsString("grant_type=authorization_code")))
                .andExpect(content().string(containsString("client_id=test-client-id")))
                .andExpect(content().string(containsString("client_secret=test-client-secret")))
                .andExpect(content().string(containsString("code=authorization-code")))
                .andRespond(withSuccess("{\"access_token\":\"google-access-token\"}", MediaType.APPLICATION_JSON));

        String accessToken = client.exchangeCodeForAccessToken("authorization-code");

        assertThat(accessToken).isEqualTo("google-access-token");
        server.verify();
    }

    @Test
    void 토큰_교환에_client_secret이_없으면_전용_예외를_던진다() {
        GoogleOAuthClient client = new GoogleOAuthClient(
                RestClient.builder(), "test-client-id", "", REDIRECT_URI);

        assertThatThrownBy(() -> client.exchangeCodeForAccessToken("authorization-code"))
                .isInstanceOf(OAuthConfigurationException.class)
                .hasMessage("Google OAuth configuration is incomplete")
                .hasMessageNotContaining("client-secret");
    }

    @Test
    void UserInfo에서_sub와_검증된_이메일을_읽는다() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GoogleOAuthClient client = new GoogleOAuthClient(
                builder, "test-client-id", "", REDIRECT_URI);

        server.expect(once(), requestTo("https://openidconnect.googleapis.com/v1/userinfo"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer google-access-token"))
                .andRespond(withSuccess(
                        "{\"sub\":\"google-123\",\"email\":\"member@example.com\","
                                + "\"email_verified\":true,\"name\":\"Google Member\"}",
                        MediaType.APPLICATION_JSON));

        GoogleOAuthClient.GoogleProfile profile = client.getUserProfile("google-access-token");

        assertThat(profile.providerId()).isEqualTo("google-123");
        assertThat(profile.email()).isEqualTo("member@example.com");
        assertThat(profile.emailVerified()).isTrue();
        assertThat(profile.nickname()).isEqualTo("Google Member");
        server.verify();
    }
}
