package com.nomango.nomango.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OAuthAuthorizeResponseDto {
    private String authorizationUrl;
    private String state;
}
