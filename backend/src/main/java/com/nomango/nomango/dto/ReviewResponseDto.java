package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Review;
import lombok.*;

@Getter
@AllArgsConstructor
public class ReviewResponseDto {
    private Long id;
    private String email;
    private String nickname;
    private String comment;
    private Double rating;
    private java.util.List<String> photos;

    public static ReviewResponseDto fromEntity(Review review) {
        return new ReviewResponseDto(
                review.getId(),
                review.getUser().getEmail(),
                review.getUser().getNickname(),
                review.getComment(),
                review.getRating(),
                java.util.List.of()
        );
    }
}