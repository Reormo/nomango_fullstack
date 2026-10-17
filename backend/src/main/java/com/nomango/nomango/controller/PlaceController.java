package com.nomango.nomango.controller;

import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.service.PlaceService;
import com.nomango.nomango.service.RecentSearchService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // REST API 컨트롤러
@RequestMapping("/api/places") // 장소 관련 API 기본 주소
public class PlaceController {

    private final PlaceService placeService;
    private final RecentSearchService recentSearchService;

    // 생성자 주입
    public PlaceController(PlaceService placeService, RecentSearchService recentSearchService) {
        this.placeService = placeService;
        this.recentSearchService = recentSearchService;
    }

    // 장소 등록
    @PostMapping
    public PlaceResponseDto createPlace(@RequestBody Place place) {
        return PlaceResponseDto.fromEntity(placeService.createPlace(place));
    }

    // 전체 장소 조회
    @GetMapping
    public List<PlaceResponseDto> getAllPlaces() {
        return placeService.getAllPlaces().stream()
                .map(PlaceResponseDto::fromEntity)
                .toList();
    }

    // 장소 검색 및 최근 검색어 기록
    @GetMapping("/search")
    public List<PlaceResponseDto> searchPlaces(
            @RequestParam String keyword,
            @AuthenticationPrincipal String email
    ) {
        List<PlaceResponseDto> results = placeService.searchPlaces(keyword);
        recentSearchService.recordSearch(email, keyword);
        return results;
    }

    // 특정 장소 조회
    @GetMapping("/{id}")
    public PlaceResponseDto getPlaceById(@PathVariable Long id) {
        return PlaceResponseDto.fromEntity(placeService.getPlaceById(id));
    }

    // 장소 삭제
    @DeleteMapping("/{id}")
    public String deletePlace(@PathVariable Long id) {
        placeService.deletePlace(id);
        return "장소 삭제 완료";
    }
}
