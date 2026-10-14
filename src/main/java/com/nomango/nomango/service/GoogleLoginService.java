package com.nomango.nomango.service;

import com.nomango.nomango.dto.OAuthAuthorizeResponseDto;
import com.nomango.nomango.dto.OAuthLoginRequestDto;
import com.nomango.nomango.dto.SocialLoginResponseDto;
import com.nomango.nomango.entity.AuthProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class GoogleLoginService {

    private final GoogleOAuthClient googleOAuthClient;
    private final OAuthStateService stateService;
    private final SocialLoginUserService socialLoginUserService;

    public GoogleLoginService(
            GoogleOAuthClient googleOAuthClient,
            OAuthStateService stateService,
            SocialLoginUserService socialLoginUserService
    ) {
        this.googleOAuthClient = googleOAuthClient;
        this.stateService = stateService;
        this.socialLoginUserService = socialLoginUserService;
    }

    public OAuthAuthorizeResponseDto getAuthorizationInfo() {
        String state = stateService.issueState(AuthProvider.GOOGLE);
        String authorizationUrl = googleOAuthClient.buildAuthorizationUrl(state);
        return new OAuthAuthorizeResponseDto(authorizationUrl, state);
    }

    public SocialLoginResponseDto login(OAuthLoginRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Google 로그인 요청이 없습니다.");
        }

        stateService.validateAndConsume(AuthProvider.GOOGLE, request.getState());
        String googleAccessToken = googleOAuthClient.exchangeCodeForAccessToken(request.getCode());
        GoogleOAuthClient.GoogleProfile profile = googleOAuthClient.getUserProfile(googleAccessToken);
        String verifiedEmail = isUsableGoogleEmail(profile) ? profile.email() : null;

        return socialLoginUserService.loginOrCreate(
                AuthProvider.GOOGLE,
                profile.providerId(),
                verifiedEmail,
                profile.nickname()
        );
    }

    private boolean isUsableGoogleEmail(GoogleOAuthClient.GoogleProfile profile) {
        return StringUtils.hasText(profile.email()) && profile.emailVerified();
    }
}
