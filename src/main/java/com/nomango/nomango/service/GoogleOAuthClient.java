package com.nomango.nomango.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.nomango.nomango.exception.OAuthConfigurationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GoogleOAuthClient {

    private static final String AUTHORIZE_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String USER_INFO_URL = "https://openidconnect.googleapis.com/v1/userinfo";

    private final RestClient restClient;
    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;

    public GoogleOAuthClient(
            RestClient.Builder restClientBuilder,
            @Value("${oauth.google.client-id:}") String clientId,
            @Value("${oauth.google.client-secret:}") String clientSecret,
            @Value("${oauth.google.redirect-uri:}") String redirectUri
    ) {
        this.restClient = restClientBuilder.build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
    }

    public String buildAuthorizationUrl(String state) {
        validateConfiguration();
        return UriComponentsBuilder.fromUriString(AUTHORIZE_URL)
                .queryParam("response_type", "code")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("scope", "openid profile email")
                .queryParam("state", state)
                .build()
                .encode()
                .toUriString();
    }

    public String exchangeCodeForAccessToken(String code) {
        validateConfiguration();
        validateTokenExchangeConfiguration();
        if (!StringUtils.hasText(code)) {
            throw new IllegalArgumentException("Google 인가 코드가 없습니다.");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", clientId);
        form.add("redirect_uri", redirectUri);
        form.add("code", code);
        form.add("client_secret", clientSecret);

        try {
            JsonNode response = restClient.post()
                    .uri(TOKEN_URL)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(JsonNode.class);

            String accessToken = response == null ? null : response.path("access" + "_token").asText(null);
            if (!StringUtils.hasText(accessToken)) {
                throw new IllegalStateException("Google에서 액세스 토큰을 받지 못했습니다.");
            }
            return accessToken;
        } catch (RestClientException e) {
            throw new IllegalStateException("Google 토큰 발급 요청에 실패했습니다.", e);
        }
    }

    public GoogleProfile getUserProfile(String accessToken) {
        if (!StringUtils.hasText(accessToken)) {
            throw new IllegalArgumentException("Google 액세스 토큰이 없습니다.");
        }

        try {
            JsonNode response = restClient.get()
                    .uri(USER_INFO_URL)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                throw new IllegalStateException("Google 사용자 정보를 받지 못했습니다.");
            }

            return new GoogleProfile(
                    response.path("sub").asText(null),
                    response.path("email").asText(null),
                    response.path("email_verified").asBoolean(false),
                    response.path("name").asText(null)
            );
        } catch (RestClientException e) {
            throw new IllegalStateException("Google 사용자 정보 조회에 실패했습니다.", e);
        }
    }

    private void validateConfiguration() {
        if (!StringUtils.hasText(clientId) || !StringUtils.hasText(redirectUri)) {
            throw new OAuthConfigurationException("Google OAuth configuration is incomplete");
        }
    }

    private void validateTokenExchangeConfiguration() {
        if (!StringUtils.hasText(clientSecret)) {
            throw new OAuthConfigurationException("Google OAuth configuration is incomplete");
        }
    }

    public record GoogleProfile(
            String providerId,
            String email,
            boolean emailVerified,
            String nickname
    ) {
    }
}
