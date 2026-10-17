package com.nomango.nomango.service;

import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.util.PlaceCategoryClassifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service // 서비스 계층 클래스임을 Spring에 등록
public class PlaceService {

    private final PlaceRepository placeRepository;

    // 생성자 주입 방식으로 Repository 사용
    public PlaceService(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    // 장소 저장
    public Place createPlace(Place place) {
        if (place.getPlaceCategory() == null) {
            place.setPlaceCategory(PlaceCategoryClassifier.classify(place));
        }
        return placeRepository.save(place);
    }

    // 전체 장소 조회
    public List<Place> getAllPlaces() {
        return placeRepository.findAll();
    }

    public List<PlaceResponseDto> searchPlaces(String rawKeyword) {
        String keyword = RecentSearchService.normalizeKeyword(rawKeyword);
        return placeRepository.searchByKeyword(keyword).stream()
                .map(PlaceResponseDto::fromEntity)
                .toList();
    }

    // 특정 장소 조회
    public Place getPlaceById(Long id) {
        return placeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 장소를 찾을 수 없습니다."));
    }

    // 장소 삭제
    public void deletePlace(Long id) {
        placeRepository.deleteById(id);
    }
}
