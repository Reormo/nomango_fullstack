package com.nomango.nomango.service;

import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.Destination;
import com.nomango.nomango.entity.DestinationScope;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import com.nomango.nomango.repository.DestinationRepository;
import com.nomango.nomango.repository.PlaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaceServiceTest {

    @Mock
    private PlaceRepository placeRepository;

    @Mock
    private DestinationRepository destinationRepository;

    private PlaceService placeService;

    @BeforeEach
    void setUp() {
        placeService = new PlaceService(placeRepository, destinationRepository);
    }

    @Test
    void 새_장소는_여행지를_연결하고_저장하기_전에_장소_분류를_확정한다() {
        Place place = new Place(
                " 서울 ",
                "서울숲 공원",
                "HEALING",
                "도심 속 대형 공원",
                "서울특별시 성동구",
                37.5444,
                127.0374,
                null
        );
        Destination destination = new Destination(
                "seoul", "서울", "KR", "대한민국", DestinationScope.DOMESTIC
        );
        when(destinationRepository.findByName("서울")).thenReturn(Optional.of(destination));
        when(placeRepository.save(place)).thenReturn(place);

        Place saved = placeService.createPlace(place);

        assertEquals("서울", saved.getRegion());
        assertSame(destination, saved.getDestination());
        assertEquals(PlaceCategory.NATURE, saved.getPlaceCategory());
        verify(placeRepository).save(place);
    }

    @Test
    void 등록되지_않은_지역은_저장하지_않는다() {
        Place place = new Place("미등록도시", "테스트 장소", "HEALING", "설명", "주소", 0.0, 0.0, null);
        when(destinationRepository.findByName("미등록도시")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> placeService.createPlace(place));
        verify(placeRepository, never()).save(any());
    }

    @Test
    void 비어_있는_지역은_여행지_조회도_없이_거부한다() {
        Place place = new Place("  ", "테스트 장소", "HEALING", "설명", "주소", 0.0, 0.0, null);

        assertThrows(IllegalArgumentException.class, () -> placeService.createPlace(place));
        verifyNoInteractions(destinationRepository);
        verify(placeRepository, never()).save(any());
    }

    @Test
    void 검색어의_앞뒤와_연속_공백을_정리해서_장소를_검색한다() {
        Place place = new Place(
                "서울",
                "서울 숲",
                "자연",
                "도심 공원",
                "서울특별시 성동구",
                37.5444,
                127.0374,
                null
        );
        when(placeRepository.searchByKeyword("서울 숲")).thenReturn(List.of(place));

        List<PlaceResponseDto> results = placeService.searchPlaces("  서울   숲  ");

        assertEquals(1, results.size());
        assertEquals("서울 숲", results.get(0).getName());
        assertEquals("서울", results.get(0).getRegion());
        assertEquals("자연", results.get(0).getTheme());
        verify(placeRepository).searchByKeyword("서울 숲");
    }

    @Test
    void 빈_검색어는_검색하지_않는다() {
        assertThrows(IllegalArgumentException.class, () -> placeService.searchPlaces("   "));

        verifyNoInteractions(placeRepository);
    }
}
