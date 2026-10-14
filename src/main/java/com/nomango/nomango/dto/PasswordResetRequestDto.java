package com.nomango.nomango.dto;

import lombok.Getter;

@Getter
public class PasswordResetRequestDto {
    private String email;
    private String newPassword;
}
