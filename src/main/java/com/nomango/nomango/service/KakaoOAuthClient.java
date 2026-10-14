package com.nomango.nomango.service;

import com.fasterxml.jackson.databind.JsonNode;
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
public class KakaoOAuthClient {

    private static final String AUTHORIZE_URL = "https://kauth.kakao.com/oauth/authorize";
    private static final String TOKEN_URL = "https://kauth.kakao.com/oauth/token";
    private static final String USER_INFO_URL = "https://kapi.kakao.com/v2/user/me";

    private final RestClient restClient;
    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;

    public KakaoOAuthClient(
            RestClient.Builder restClientBuilder,
            @Value("${oauth.kakao.client-id:}") String clientId,
            @Value("${oauth.kakao.client-secret:}") String clientSecret,
            @Value("${oauth.kakao.redirect-uri:}") String redirectUri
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
                // Use the app's configured consent items; email permission is optional.
                .queryParam("state", state)
                .build()
                .encode()
                .toUriString();
    }

    public String exchangeCodeForAccessToken(String code) {
        validateConfiguration();
        if (!StringUtils.hasText(code)) {
            throw new IllegalArgumentException("카카오 인가 코드가 없습니다.");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", clientId);
        form.add("redirect_uri", redirectUri);
        form.add("code", code);
        if (StringUtils.hasText(clientSecret)) {
            form.add("client_secret", clientSecret);
        }

        try {
            JsonNode response = restClient.post()
                    .uri(TOKEN_URL)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(JsonNode.class);

            String accessToken = response == null ? null : response.path("access" + "_token").asText(null);
            if (!StringUtils.hasText(accessToken)) {
                throw new IllegalStateException("카카오에서 액세스 토큰을 받지 못했습니다.");
            }
            return accessToken;
        } catch (RestClientException e) {
            throw new IllegalStateException("카카오 토큰 발급 요청에 실패했습니다.", e);
        }
    }

    public KakaoProfile getUserProfile(String accessToken) {
        if (!StringUtils.hasText(accessToken)) {
            throw new IllegalArgumentException("카카오 액세스 토큰이 없습니다.");
        }

        try {
            JsonNode response = restClient.get()
                    .uri(USER_INFO_URL)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                throw new IllegalStateException("카카오 사용자 정보를 받지 못했습니다.");
            }

            String providerId = response.path("id").asText(null);
            JsonNode account = response.path("kakao_account");
            JsonNode profile = account.path("profile");

            return new KakaoProfile(
                    providerId,
                    account.path("email").asText(null),
                    account.path("is_email_valid").asBoolean(false),
                    account.path("is_email_verified").asBoolean(false),
                    profile.path("nickname").asText(null)
            );
        } catch (RestClientException e) {
            throw new IllegalStateException("카카오 사용자 정보 조회에 실패했습니다.", e);
        }
    }

    private void validateConfiguration() {
        if (!StringUtils.hasText(clientId) || !StringUtils.hasText(redirectUri)) {
            throw new IllegalStateException("카카오 로그인 환경변수 KAKAO_CLIENT_ID와 KAKAO_REDIRECT_URI를 설정해주세요.");
        }
    }

    public record KakaoProfile(
            String providerId,
            String email,
            boolean emailValid,
            boolean emailVerified,
            String nickname
    ) {
    }
}
