package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Inquiry;
import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class InquiryResponseDto {
    private Long id;
    private String title;
    private String content;
    private String userEmail;
    private String answer;
    private boolean isAnswered;

    public static InquiryResponseDto fromEntity(Inquiry inquiry) {
        return InquiryResponseDto.builder()
                .id(inquiry.getId())
                .title(inquiry.getTitle())
                .content(inquiry.getContent())
                .userEmail(inquiry.getUser().getEmail())
                .answer(inquiry.getAnswer())
                .isAnswered(inquiry.isAnswered())
                .build();
    }
}