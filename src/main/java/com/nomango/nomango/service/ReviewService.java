package com.nomango.nomango.service;

import com.nomango.nomango.dto.*;
import com.nomango.nomango.entity.*;
import com.nomango.nomango.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;

    public void addReview(String email, Long placeId, ReviewRequestDto dto) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Place place = placeRepository.findById(placeId).orElseThrow();
        reviewRepository.save(new Review(dto.getComment(), dto.getRating(), user, place));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDto> getReviews(Long placeId) {
        return reviewRepository.findByPlaceId(placeId).stream()
                .map(ReviewResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
}