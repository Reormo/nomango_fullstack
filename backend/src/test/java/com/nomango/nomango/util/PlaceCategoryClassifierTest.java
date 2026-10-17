package com.nomango.nomango.util;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlaceCategoryClassifierTest {

    @Test
    void 기존_placeType은_유지하면서_사용자용_분류를_계산한다() {
        assertCategory(place("익선동 한옥거리", "FOOD", "RESTAURANT", "한옥 식당과 카페"), PlaceCategory.FOOD);
        assertCategory(place("시그니엘 서울", "HEALING", "HOTEL", "럭셔리 호텔"), PlaceCategory.STAY);

        assertCategory(place("경복궁", "HEALING", "ATTRACTION", "조선 시대 궁궐"), PlaceCategory.CULTURE);
        assertCategory(place("국립중앙박물관", "ACTIVITY", "ATTRACTION", "역사 문화 전시"), PlaceCategory.CULTURE);

        assertCategory(place("서울숲 공원", "HEALING", "ATTRACTION", "도심 속 공원"), PlaceCategory.NATURE);
        assertCategory(place("도이인타논 국립공원", "ACTIVITY", "ATTRACTION", "태국 최고봉 자연"), PlaceCategory.NATURE);

        assertCategory(place("린쿠 프리미엄 아울렛", "ACTIVITY", "ATTRACTION", "해변가 쇼핑"), PlaceCategory.SHOPPING);
        assertCategory(place("홍콩 디즈니랜드", "ACTIVITY", "ATTRACTION", "대형 테마파크"), PlaceCategory.EXPERIENCE);

        assertCategory(place("도쿄 타워", "PHOTO", "ATTRACTION", "도쿄 대표 랜드마크"), PlaceCategory.LANDMARK);
    }

    @Test
    void theme과_placeCategory는_서로_다른_개념이다() {
        Place activeNature = place(
                "북한산국립공원",
                "ACTIVITY",
                "ATTRACTION",
                "서울에서 등산을 즐기는 국립공원"
        );

        assertThat(PlaceCategoryClassifier.classify(activeNature)).isEqualTo(PlaceCategory.NATURE);
        assertThat(activeNature.getTheme()).isEqualTo("ACTIVITY");
    }

    private static Place place(String name, String theme, String placeType, String description) {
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

    private static void assertCategory(Place place, PlaceCategory expected) {
        assertThat(PlaceCategoryClassifier.classify(place)).isEqualTo(expected);
    }
}
