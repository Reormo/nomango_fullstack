package com.nomango.nomango.data;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import com.nomango.nomango.repository.PlaceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PlaceCategoryBackfillRunnerTest {

    @Test
    void 기존에_저장된_오분류도_새_규칙으로_보정한다() throws Exception {
        Place culture = place("시텐노지", "HEALING", "일본 최초의 사찰과 전통 정원", "ATTRACTION");
        culture.setPlaceCategory(PlaceCategory.NATURE);

        Place shopping = place("긴자 식스", "ACTIVITY", "긴자의 대형 복합 쇼핑몰", "RESTAURANT");
        shopping.setPlaceCategory(PlaceCategory.FOOD);

        PlaceRepository repository = mock(PlaceRepository.class);
        when(repository.findAll()).thenReturn(List.of(culture, shopping));

        PlaceCategoryBackfillRunner runner = new PlaceCategoryBackfillRunner(repository);
        runner.run(mock(ApplicationArguments.class));

        assertThat(culture.getPlaceCategory()).isEqualTo(PlaceCategory.CULTURE);
        assertThat(shopping.getPlaceCategory()).isEqualTo(PlaceCategory.SHOPPING);
        verify(repository).saveAll(List.of(culture, shopping));
    }

    @Test
    void 현재_분류가_최신_규칙과_같으면_다시_저장하지_않는다() throws Exception {
        Place nature = place("서울숲 공원", "HEALING", "도심 속 공원", "ATTRACTION");
        nature.setPlaceCategory(PlaceCategory.NATURE);

        PlaceRepository repository = mock(PlaceRepository.class);
        when(repository.findAll()).thenReturn(List.of(nature));

        PlaceCategoryBackfillRunner runner = new PlaceCategoryBackfillRunner(repository);
        runner.run(mock(ApplicationArguments.class));

        verify(repository, never()).saveAll(anyList());
    }

    private static Place place(String name, String theme, String description, String placeType) {
        return new Place(
                "테스트 지역",
                name,
                theme,
                description,
                "테스트 주소",
                37.0,
                127.0,
                placeType
        );
    }
}
