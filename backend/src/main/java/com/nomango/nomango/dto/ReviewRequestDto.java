package com.nomango.nomango.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ReviewRequestDto {
    private String comment;
    private Double rating;
}