package com.nomango.nomango.service;

import com.nomango.nomango.dto.OAuthAuthorizeResponseDto;
import com.nomango.nomango.dto.OAuthLoginRequestDto;
import com.nomango.nomango.dto.SocialLoginResponseDto;
import com.nomango.nomango.entity.AuthProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class KakaoLoginService {

    private final KakaoOAuthClient kakaoOAuthClient;
    private final OAuthStateService stateService;
    private final SocialLoginUserService socialLoginUserService;

    public KakaoLoginService(
            KakaoOAuthClient kakaoOAuthClient,
            OAuthStateService stateService,
            SocialLoginUserService socialLoginUserService
    ) {
        this.kakaoOAuthClient = kakaoOAuthClient;
        this.stateService = stateService;
        this.socialLoginUserService = socialLoginUserService;
    }

    public OAuthAuthorizeResponseDto getAuthorizationInfo() {
        String state = stateService.issueState(AuthProvider.KAKAO);
        String authorizationUrl = kakaoOAuthClient.buildAuthorizationUrl(state);
        return new OAuthAuthorizeResponseDto(authorizationUrl, state);
    }

    public SocialLoginResponseDto login(OAuthLoginRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("카카오 로그인 요청이 없습니다.");
        }

        stateService.validateAndConsume(AuthProvider.KAKAO, request.getState());
        String kakaoAccessToken = kakaoOAuthClient.exchangeCodeForAccessToken(request.getCode());
        KakaoOAuthClient.KakaoProfile profile = kakaoOAuthClient.getUserProfile(kakaoAccessToken);

        String verifiedEmail = isUsableKakaoEmail(profile) ? profile.email() : null;
        return socialLoginUserService.loginOrCreate(
                AuthProvider.KAKAO,
                profile.providerId(),
                verifiedEmail,
                profile.nickname()
        );
    }

    private boolean isUsableKakaoEmail(KakaoOAuthClient.KakaoProfile profile) {
        return StringUtils.hasText(profile.email())
                && profile.emailValid()
                && profile.emailVerified();
    }

}
