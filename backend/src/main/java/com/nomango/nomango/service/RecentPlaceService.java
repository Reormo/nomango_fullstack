package com.nomango.nomango.service;

import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.*;
import com.nomango.nomango.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RecentPlaceService {
    private final RecentPlaceRepository recentPlaceRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;

    public void addRecentPlace(String email, Long placeId) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Place place = placeRepository.findById(placeId).orElseThrow();
        recentPlaceRepository.save(new RecentPlace(user, place));
    }

    @Transactional(readOnly = true)
    public List<PlaceResponseDto> getRecentPlaces(String email) {
        return recentPlaceRepository.findByUserEmailOrderByViewedAtDesc(email, PageRequest.of(0, 20))
                .stream()
                .map(rp -> PlaceResponseDto.fromEntity(rp.getPlace()))
                .collect(Collectors.toList());
    }
}