package com.nomango.nomango.dto;

// averageRating is null when the place has no reviews; never synthesize a score.
public record PlaceEngagementDto(Long placeId, long likeCount, long reviewCount, Double averageRating) {}
