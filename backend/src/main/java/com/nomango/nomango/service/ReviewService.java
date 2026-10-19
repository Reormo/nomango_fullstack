package com.nomango.nomango.service;

import com.nomango.nomango.dto.*;
import com.nomango.nomango.entity.*;
import com.nomango.nomango.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.multipart.MultipartFile;
import com.nomango.nomango.dto.ReviewPageDto;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final ReviewPhotoRepository reviewPhotoRepository;
    private final ReviewPhotoStorage reviewPhotoStorage;

    public void addReview(String email, Long placeId, ReviewRequestDto dto) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("로그인이 필요합니다.");
        }
        if (placeId == null || placeId <= 0 || dto == null) {
            throw new IllegalArgumentException("올바른 장소와 리뷰를 입력해 주세요.");
        }
        String comment = dto.getComment() == null ? "" : dto.getComment().trim();
        Double rating = dto.getRating();
        if (comment.isEmpty() || comment.length() > 255 || rating == null ||
                !Double.isFinite(rating) || rating < 1 || rating > 5 || rating % 1 != 0) {
            throw new IllegalArgumentException("리뷰는 255자 이내, 별점은 1~5점으로 입력해 주세요.");
        }
        User user = userRepository.findByEmail(email).orElseThrow();
        Place place = placeRepository.findById(placeId).orElseThrow();
        reviewRepository.save(new Review(comment, rating, user, place));
    }

    @Transactional
    public ReviewResponseDto addReviewWithPhotos(String email, Long placeId, ReviewRequestDto dto,
                                                List<MultipartFile> photos) {
        validateInput(email, placeId, dto);
        reviewPhotoStorage.validate(photos);
        reviewPhotoStorage.requireConfigured();
        User user = userRepository.findByEmail(email).orElseThrow();
        Place place = placeRepository.findById(placeId).orElseThrow();
        Review review = reviewRepository.saveAndFlush(new Review(dto.getComment().trim(), dto.getRating(), user, place));
        var uploads = reviewPhotoStorage.upload(photos);
        try {
            for (int i = 0; i < uploads.size(); i++) {
                var photo = uploads.get(i);
                reviewPhotoRepository.save(new ReviewPhoto(review, photo.key(), photo.type(), i));
            }
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override public void afterCompletion(int status) {
                        if (status != TransactionSynchronization.STATUS_COMMITTED) reviewPhotoStorage.cleanup(uploads);
                    }
                });
            }
            return withPhotoUrls(review, uploads.stream().map(ReviewPhotoStorage.Uploaded::key).toList());
        } catch (RuntimeException error) {
            reviewPhotoStorage.cleanup(uploads);
            throw error;
        }
    }

    private void validateInput(String email, Long placeId, ReviewRequestDto dto) {
        if (email == null || email.isBlank() || placeId == null || placeId <= 0 || dto == null) {
            throw new IllegalArgumentException("올바른 로그인과 장소 정보를 확인해 주세요.");
        }
        String comment = dto.getComment() == null ? "" : dto.getComment().trim();
        Double rating = dto.getRating();
        if (comment.isEmpty() || comment.length() > 255 || rating == null ||
                !Double.isFinite(rating) || rating < 1 || rating > 5 || rating % 1 != 0) {
            throw new IllegalArgumentException("리뷰는 255자 이내, 별점은 1~5점으로 입력해 주세요.");
        }
    }

    private ReviewResponseDto withPhotoUrls(Review review, List<String> keys) {
        return new ReviewResponseDto(review.getId(), review.getUser().getEmail(),
                review.getComment(), review.getRating(), keys.stream().map(reviewPhotoStorage::publicUrl).toList());
    }

    @Transactional(readOnly = true)
    public ReviewPageDto getReviewPage(Long placeId, int page, int size) {
        if (placeId == null || placeId <= 0 || page < 0 || page > 10000 || size < 1 || size > 10) {
            throw new IllegalArgumentException("리뷰 페이지 범위가 올바르지 않습니다.");
        }
        var result = reviewRepository.findByPlaceId(placeId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")));
        List<Long> ids = result.getContent().stream().map(Review::getId).toList();
        Map<Long, List<ReviewPhoto>> grouped = ids.isEmpty() ? Collections.emptyMap() :
                reviewPhotoRepository.findByReviewIdInOrderByReviewIdAscDisplayOrderAsc(ids).stream()
                        .collect(Collectors.groupingBy(photo -> photo.getReview().getId()));
        var items = result.getContent().stream().map(review -> withPhotoUrls(review,
                grouped.getOrDefault(review.getId(), List.of()).stream().map(ReviewPhoto::getObjectKey).toList())).toList();
        return new ReviewPageDto(items, result.getNumber(), result.getTotalPages(),
                result.getTotalElements(), reviewRepository.averageRatingByPlaceId(placeId));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDto> getReviews(Long placeId) {
        return reviewRepository.findByPlaceId(placeId).stream()
                .map(ReviewResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
}