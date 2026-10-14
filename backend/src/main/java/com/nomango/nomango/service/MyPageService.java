package com.nomango.nomango.service;

import com.nomango.nomango.dto.MyPageStatsDto;
import com.nomango.nomango.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyPageService {
    private final SavedPlaceRepository savedPlaceRepository;
    private final ReviewRepository reviewRepository;
    private final TripRepository tripRepository;

    public MyPageStatsDto getMyStats(String email) {
        return MyPageStatsDto.builder()
                .visitedPlacesCount(tripRepository.countByUserEmail(email))
                .savedPlacesCount(savedPlaceRepository.countByFolderUserEmail(email))
                .reviewsCount(reviewRepository.countByUserEmail(email))
                .build();
    }
}