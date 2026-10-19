package com.nomango.nomango.dto;

import java.util.List;

public record MyReviewPageDto(List<MyReviewDto> content, int page,
                              int totalPages, long totalElements) {}
