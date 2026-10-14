package com.nomango.nomango.dto;

import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class MyPageStatsDto {
    private Long visitedPlacesCount; // 다녀온 곳
    private Long savedPlacesCount;   // 저장한 곳
    private Long reviewsCount;       // 작성한 리뷰
}