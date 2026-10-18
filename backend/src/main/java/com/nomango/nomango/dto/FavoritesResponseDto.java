package com.nomango.nomango.dto;

import java.util.List;

public record FavoritesResponseDto(Long folderId, List<Long> placeIds) {}
