package com.nomango.nomango.dto;

import java.util.List;

public record MyReviewDto(Long id, Long placeId, String placeName,
                          Double rating, String comment, List<String> photos,
                          String region, String placeCategoryLabel, boolean photosUnavailable,
                          Double latitude, Double longitude, String address) {}
