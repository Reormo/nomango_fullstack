package com.nomango.nomango.service;

import com.nomango.nomango.dto.PlaceEngagementDto;
import com.nomango.nomango.entity.FolderSystemType;
import com.nomango.nomango.repository.PlaceCountProjection;
import com.nomango.nomango.repository.PlaceAverageRatingProjection;
import com.nomango.nomango.repository.ReviewRepository;
import com.nomango.nomango.repository.SavedPlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlaceEngagementService {
    private static final int MAX_IDS = 100;
    private final SavedPlaceRepository savedPlaceRepository;
    private final ReviewRepository reviewRepository;

    public List<PlaceEngagementDto> getCounts(List<Long> inputIds) {
        if (inputIds == null || inputIds.isEmpty() || inputIds.size() > MAX_IDS ||
                inputIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("장소 ID를 1~100개 입력해주세요.");
        }
        List<Long> ids = List.copyOf(new LinkedHashSet<>(inputIds));
        Map<Long, Long> likes = savedPlaceRepository
                .countUniqueLikesByPlaceIds(ids, FolderSystemType.FAVORITES)
                .stream().collect(Collectors.toMap(PlaceCountProjection::getPlaceId,
                        PlaceCountProjection::getItemCount));
        Map<Long, Long> reviews = reviewRepository.countByPlaceIds(ids)
                .stream().collect(Collectors.toMap(PlaceCountProjection::getPlaceId,
                        PlaceCountProjection::getItemCount));
        Map<Long, Double> averages = reviewRepository.averageRatingsByPlaceIds(ids)
                .stream().filter(row -> row.getAverageRating() != null)
                .collect(Collectors.toMap(PlaceAverageRatingProjection::getPlaceId,
                        PlaceAverageRatingProjection::getAverageRating));
        return ids.stream()
                .map(id -> new PlaceEngagementDto(id, likes.getOrDefault(id, 0L),
                        reviews.getOrDefault(id, 0L), averages.get(id)))
                .toList();
    }
}
