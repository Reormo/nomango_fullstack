package com.nomango.nomango.dto;

import com.nomango.nomango.entity.AuthProvider;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class MyPageProfileDto {
    private String nickname;
    private String email;
    private boolean emailAvailable;
    private AuthProvider provider;
}
