package com.nomango.nomango.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SocialLoginResponseDto {
    private String token;
    private String tokenType;
    private boolean newUser;
}
