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
        if (email == null || email.isBlank()) throw new IllegalArgumentException("로그인이 필요합니다.");
        if (placeId == null || placeId <= 0) throw new IllegalArgumentException("장소 식별자가 올바르지 않습니다.");
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new IllegalArgumentException("장소를 찾을 수 없습니다."));
        recentPlaceRepository.save(new RecentPlace(user, place));
    }

    @Transactional(readOnly = true)
    public List<PlaceResponseDto> getRecentPlaces(String email) {
        return recentPlaceRepository.findLatestDistinctPlaces(email, PageRequest.of(0, 20))
                .stream()
                .map(rp -> PlaceResponseDto.fromEntity(rp.getPlace()))
                .collect(Collectors.toList());
    }
}