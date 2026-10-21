package com.nomango.nomango.service;

import com.nomango.nomango.dto.MyReviewDto;
import com.nomango.nomango.dto.MyReviewPageDto;
import com.nomango.nomango.entity.ReviewPhoto;
import com.nomango.nomango.util.PlaceCategoryClassifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.nomango.nomango.repository.ReviewPhotoRepository;
import com.nomango.nomango.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyReviewQueryService {
    private final ReviewRepository reviews;
    private final ReviewPhotoRepository photos;
    private final ReviewPhotoStorage storage;

    public MyReviewPageDto list(String email, int page, int size) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("로그인이 필요합니다.");
        if (page < 0 || page > 10000 || size < 1 || size > 20) {
            throw new IllegalArgumentException("리뷰 페이지 범위가 올바르지 않습니다.");
        }
        var result = reviews.findByUserEmailOrderByIdDesc(email, PageRequest.of(page, size));
        List<Long> ids = result.getContent().stream().map(review -> review.getId()).toList();
        Map<Long, List<ReviewPhoto>> grouped = ids.isEmpty() ? Map.of() :
                photos.findByReviewIdInOrderByReviewIdAscDisplayOrderAsc(ids).stream()
                        .collect(Collectors.groupingBy(photo -> photo.getReview().getId()));
        List<MyReviewDto> items = result.getContent().stream().map(review -> {
            var keys = grouped.getOrDefault(review.getId(), List.of());
            boolean photosUnavailable = false;
            List<String> photoUrls;
            try {
                photoUrls = keys.stream().map(photo -> storage.publicUrl(photo.getObjectKey())).toList();
            } catch (ResponseStatusException error) {
                // Missing public R2 URL must not hide the owner's text reviews.
                if (error.getStatusCode() != HttpStatus.SERVICE_UNAVAILABLE) throw error;
                photoUrls = List.of();
                photosUnavailable = !keys.isEmpty();
            }
            var place = review.getPlace();
            var category = place.getPlaceCategory() != null
                    ? place.getPlaceCategory() : PlaceCategoryClassifier.classify(place);
            return new MyReviewDto(review.getId(), place.getId(), place.getName(),
                    review.getRating(), review.getComment(), photoUrls,
                    place.getRegion(), category.getLabel(), photosUnavailable,
                    place.getLatitude(), place.getLongitude(), place.getAddress());
        }).toList();
        return new MyReviewPageDto(items, result.getNumber(), result.getTotalPages(),
                result.getTotalElements());
    }
}
