package com.nomango.nomango.dto;

import com.nomango.nomango.entity.RecentSearch;

import java.time.LocalDateTime;

public record RecentSearchResponseDto(
        Long id,
        String keyword,
        LocalDateTime searchedAt
) {
    public static RecentSearchResponseDto fromEntity(RecentSearch recentSearch) {
        return new RecentSearchResponseDto(
                recentSearch.getId(),
                recentSearch.getKeyword(),
                recentSearch.getSearchedAt()
        );
    }
}
