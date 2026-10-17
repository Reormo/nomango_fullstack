package com.nomango.nomango.service;

import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import com.nomango.nomango.repository.PlaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaceServiceTest {

    @Mock
    private PlaceRepository placeRepository;

    private PlaceService placeService;

    @BeforeEach
    void setUp() {
        placeService = new PlaceService(placeRepository);
    }

    @Test
    void 새_장소는_저장하기_전에_장소_분류를_확정한다() {
        Place place = new Place(
                "서울",
                "서울숲 공원",
                "HEALING",
                "도심 속 대형 공원",
                "서울특별시 성동구",
                37.5444,
                127.0374,
                "ATTRACTION"
        );
        when(placeRepository.save(place)).thenReturn(place);

        Place saved = placeService.createPlace(place);

        assertEquals(PlaceCategory.NATURE, saved.getPlaceCategory());
        verify(placeRepository).save(place);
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
                "관광지"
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
