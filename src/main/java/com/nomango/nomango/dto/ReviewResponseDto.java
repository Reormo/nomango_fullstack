package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Review;
import lombok.*;

@Getter
@AllArgsConstructor
public class ReviewResponseDto {
    private Long id;
    private String email;
    private String comment;
    private Double rating;

    public static ReviewResponseDto fromEntity(Review review) {
        return new ReviewResponseDto(
                review.getId(),
                review.getUser().getEmail(),
                review.getComment(),
                review.getRating()
        );
    }
}