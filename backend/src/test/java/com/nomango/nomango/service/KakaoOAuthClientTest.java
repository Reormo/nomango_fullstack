package com.nomango.nomango.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import static org.assertj.core.api.Assertions.assertThat;

class KakaoOAuthClientTest {

    @Test
    void authorizationUsesConfiguredConsentItemsWithoutRequestingEmailScope() {
        String redirectUri = "http://localhost:3000/oauth/kakao/callback";
        KakaoOAuthClient client = new KakaoOAuthClient(
                RestClient.builder(), "test-client-id", "", redirectUri);

        var uri = UriComponentsBuilder.fromUriString(
                client.buildAuthorizationUrl("test-state")).build();

        assertThat(uri.getScheme()).isEqualTo("https");
        assertThat(uri.getHost()).isEqualTo("kauth.kakao.com");
        assertThat(uri.getPath()).isEqualTo("/oauth/authorize");
        assertThat(uri.getQueryParams()).doesNotContainKey("scope");
        assertThat(uri.getQueryParams().getFirst("response_type")).isEqualTo("code");
        assertThat(uri.getQueryParams().getFirst("client_id")).isEqualTo("test-client-id");
        assertThat(uri.getQueryParams().getFirst("redirect_uri")).isEqualTo(redirectUri);
        assertThat(uri.getQueryParams().getFirst("state")).isEqualTo("test-state");
        assertThat(uri.getQueryParams()).doesNotContainKey("client_secret");
    }
}
