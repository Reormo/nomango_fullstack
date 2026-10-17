package com.nomango.nomango.util;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlaceCategoryClassifierTest {

    @Test
    void 장소_이름과_설명만으로_사용자용_분류를_결정한다() {
        assertCategory(place("익선동 한옥거리", "FOOD", "한옥 식당과 카페"), PlaceCategory.FOOD);
        assertCategory(place("시그니엘 서울 호텔", "HEALING", "럭셔리 숙소"), PlaceCategory.STAY);

        assertCategory(place("경복궁", "HEALING", "조선 시대 궁궐"), PlaceCategory.CULTURE);
        assertCategory(place("국립중앙박물관", "ACTIVITY", "역사 문화 전시"), PlaceCategory.CULTURE);

        assertCategory(place("서울숲 공원", "HEALING", "도심 속 공원"), PlaceCategory.NATURE);
        assertCategory(place("도이인타논 국립공원", "ACTIVITY", "태국 최고봉 자연"), PlaceCategory.NATURE);

        assertCategory(place("린쿠 프리미엄 아울렛", "ACTIVITY", "해변가 쇼핑"), PlaceCategory.SHOPPING);
        assertCategory(place("홍콩 디즈니랜드", "ACTIVITY", "대형 테마파크"), PlaceCategory.EXPERIENCE);
        assertCategory(place("소라니와 온천", "HEALING", "대형 온천 시설"), PlaceCategory.EXPERIENCE);
        assertCategory(place("스타 페리", "ACTIVITY", "항구를 오가는 페리 체험"), PlaceCategory.EXPERIENCE);

        assertCategory(place("도쿄 타워", "PHOTO", "도쿄 대표 랜드마크"), PlaceCategory.LANDMARK);
    }

    @Test
    void 기존_샘플에서_발견된_오분류를_우선_보정한다() {
        assertCategory(place("오다이바 해변공원", "HEALING", "도쿄만 해변을 따라 쉬는 공원"), PlaceCategory.NATURE);
        assertCategory(place("긴자 식스", "ACTIVITY", "긴자의 대형 복합 쇼핑몰"), PlaceCategory.SHOPPING);
        assertCategory(place("우메다 공중정원", "PHOTO", "오사카 시내 전망을 보는 전망대"), PlaceCategory.LANDMARK);
        assertCategory(place("시텐노지", "HEALING", "일본 최초의 사찰과 전통 정원"), PlaceCategory.CULTURE);
        assertCategory(place("센소지", "PHOTO", "도쿄의 대표 사찰과 주변 쇼핑 거리"), PlaceCategory.CULTURE);
        assertCategory(place("츠타야 서점 다이칸야마", "HEALING", "서점과 라이프스타일 매장"), PlaceCategory.SHOPPING);
        assertCategory(place("도쿄역 마루노우치", "PHOTO", "붉은 벽돌 역사 건축과 도심 산책"), PlaceCategory.LANDMARK);
        assertCategory(place("레인보우 브리지", "PHOTO", "도쿄만을 가로지르는 대표 다리"), PlaceCategory.LANDMARK);
    }

    @Test
    void 이미_저장된_placeCategory가_있으면_그_값을_우선한다() {
        Place place = place("테스트 공원", "HEALING", "도심 공원");
        place.setPlaceCategory(PlaceCategory.CULTURE);

        assertThat(PlaceCategoryClassifier.classify(place)).isEqualTo(PlaceCategory.CULTURE);
    }

    @Test
    void theme과_placeCategory는_서로_다른_개념이다() {
        Place activeNature = place(
                "북한산국립공원",
                "ACTIVITY",
                "서울에서 등산을 즐기는 국립공원"
        );

        assertThat(PlaceCategoryClassifier.classify(activeNature)).isEqualTo(PlaceCategory.NATURE);
        assertThat(activeNature.getTheme()).isEqualTo("ACTIVITY");
    }

    private static Place place(String name, String theme, String description) {
        return new Place(
                "테스트 지역",
                name,
                theme,
                description,
                "테스트 주소",
                37.0,
                127.0,
                null
        );
    }

    private static void assertCategory(Place place, PlaceCategory expected) {
        assertThat(PlaceCategoryClassifier.classify(place)).isEqualTo(expected);
    }
}
