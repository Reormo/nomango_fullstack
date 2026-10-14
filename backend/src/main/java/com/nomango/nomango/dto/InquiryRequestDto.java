package com.nomango.nomango.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InquiryRequestDto {
    private String title;
    private String content;
}