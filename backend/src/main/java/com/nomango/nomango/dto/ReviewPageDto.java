package com.nomango.nomango.dto;

import java.util.List;

public record ReviewPageDto(List<ReviewResponseDto> content, int page, int totalPages,
                            long totalElements, Double averageRating) {}
