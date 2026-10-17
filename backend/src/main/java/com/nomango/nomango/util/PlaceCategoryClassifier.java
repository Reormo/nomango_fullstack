package com.nomango.nomango.util;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;

import java.util.Locale;
import java.util.Map;

public final class PlaceCategoryClassifier {

    private static final Map<String, PlaceCategory> NAME_OVERRIDES = Map.ofEntries(
            Map.entry("우메다 공중정원", PlaceCategory.LANDMARK),
            Map.entry("시텐노지", PlaceCategory.CULTURE),
            Map.entry("센소지", PlaceCategory.CULTURE),
            Map.entry("긴자 식스", PlaceCategory.SHOPPING),
            Map.entry("츠타야 서점 다이칸야마", PlaceCategory.SHOPPING),
            Map.entry("덴덴타운", PlaceCategory.SHOPPING),
            Map.entry("아키하바라 전자상가", PlaceCategory.SHOPPING),
            Map.entry("하라주쿠 다케시타 거리", PlaceCategory.SHOPPING),
            Map.entry("야나카 긴자", PlaceCategory.SHOPPING),
            Map.entry("아메요코", PlaceCategory.SHOPPING),
            Map.entry("가부키초", PlaceCategory.LANDMARK),
            Map.entry("가구라자카", PlaceCategory.LANDMARK),
            Map.entry("도쿄역 마루노우치", PlaceCategory.LANDMARK),
            Map.entry("레인보우 브리지", PlaceCategory.LANDMARK)
    );

    private static final String[] STAY_NAME_KEYWORDS = {
            "호텔", "리조트", "호스텔", "게스트하우스", "료칸", "펜션", "모텔", "풀빌라"
    };

    private static final String[] LANDMARK_NAME_KEYWORDS = {
            "타워", "전망대", "브리지", "교차로", "스카이워크", "skywalk"
    };

    private static final String[] FOOD_NAME_KEYWORDS = {
            "카페", "레스토랑", "식당", "푸드", "펍", "라멘", "맛집", "포차", "bar "
    };

    private static final String[] CULTURE_NAME_KEYWORDS = {
            "박물관", "미술관", "궁", "사찰", "사원", "신궁", "신사", "성당",
            "수도원", "요새", "유적", "고궁", "문화유산", "문화센터",
            "museum", "gallery", "temple", "shrine", "cathedral", "fortress", "palace"
    };

    private static final String[] SHOPPING_NAME_KEYWORDS = {
            "아울렛", "백화점", "쇼핑몰", "쇼핑센터", "상점가", "전자상가", "서점",
            "마켓", "시장", "아케이드", "파르코", "mall", "market", "outlet"
    };

    private static final String[] EXPERIENCE_NAME_KEYWORDS = {
            "테마파크", "놀이공원", "수족관", "아쿠아리움", "동물원", "케이블카",
            "관람차", "워터파크", "사파리", "스튜디오 투어", "레이싱", "루지",
            "유람선", "크루즈", "트램", "페리", "온천", "스파", "짚라인",
            "팀랩", "skywalk", "스카이워크"
    };

    private static final String[] NATURE_NAME_KEYWORDS = {
            "국립공원", "공원", "해수욕장", "해변", "비치", "숲", "산 ", "산(", "산)",
            "호수", "폭포", "정원", "식물원", "수목원", "섬", "저수지", "계곡",
            "습지", "오름", "자연공원", "해안", "beach", "park", "garden",
            "forest", "lake", "waterfall", "island"
    };

    private static final String[] STAY_TEXT_KEYWORDS = {
            "호텔", "리조트", "숙소", "숙박", "호스텔", "게스트하우스", "료칸", "펜션", "풀빌라"
    };

    private static final String[] CULTURE_TEXT_KEYWORDS = {
            "박물관", "미술관", "궁궐", "사찰", "사원", "신궁", "신사", "성당",
            "수도원", "요새", "유적", "문화유산", "museum", "gallery", "temple",
            "shrine", "cathedral", "fortress", "palace"
    };

    private static final String[] EXPERIENCE_TEXT_KEYWORDS = {
            "테마파크", "놀이공원", "수족관", "아쿠아리움", "동물원", "케이블카",
            "관람차", "워터파크", "사파리", "스튜디오 투어", "레이싱", "루지",
            "패러세일링", "호핑투어", "atv", "쿠킹 클래스", "체험", "경마장",
            "유람선", "크루즈", "트램", "페리", "온천", "스파", "짚라인",
            "미디어아트", "하이킹", "트레킹", "서핑", "스노클링", "보트"
    };

    private static final String[] SHOPPING_TEXT_KEYWORDS = {
            "대형 쇼핑몰", "복합 쇼핑몰", "쇼핑센터", "백화점", "아울렛",
            "전통 시장", "재래시장", "상점가", "쇼핑 거리", "브랜드 매장"
    };

    private static final String[] NATURE_TEXT_KEYWORDS = {
            "국립공원", "자연공원", "해수욕장", "해안 절벽", "자연 해변",
            "폭포", "계곡", "습지", "오름", "수목원", "자연 보호구역"
    };

    private static final String[] FOOD_TEXT_KEYWORDS = {
            "맛집", "먹거리", "길거리 음식", "레스토랑", "음식점", "식당", "카페",
            "미식", "푸드코트"
    };

    private PlaceCategoryClassifier() {
    }

    public static PlaceCategory classify(Place place) {
        if (place == null) {
            return PlaceCategory.LANDMARK;
        }

        if (place.getPlaceCategory() != null) {
            return place.getPlaceCategory();
        }

        String name = normalize(place.getName());
        PlaceCategory override = NAME_OVERRIDES.get(name);
        if (override != null) {
            return override;
        }

        String text = normalize(safe(place.getName()) + " " + safe(place.getDescription()));

        if (containsAny(name, STAY_NAME_KEYWORDS)) {
            return PlaceCategory.STAY;
        }
        if (containsAny(name, LANDMARK_NAME_KEYWORDS)) {
            return PlaceCategory.LANDMARK;
        }
        if (containsAny(name, CULTURE_NAME_KEYWORDS) || looksLikeCastle(name)) {
            return PlaceCategory.CULTURE;
        }
        if (containsAny(name, EXPERIENCE_NAME_KEYWORDS)) {
            return PlaceCategory.EXPERIENCE;
        }
        if (containsAny(name, NATURE_NAME_KEYWORDS)) {
            return PlaceCategory.NATURE;
        }
        if (containsAny(name, SHOPPING_NAME_KEYWORDS)) {
            if ("food".equals(normalize(place.getTheme())) && name.contains("시장")) {
                return PlaceCategory.FOOD;
            }
            return PlaceCategory.SHOPPING;
        }
        if (containsAny(name, FOOD_NAME_KEYWORDS)) {
            return PlaceCategory.FOOD;
        }

        if (containsAny(text, STAY_TEXT_KEYWORDS)) {
            return PlaceCategory.STAY;
        }
        if (containsAny(text, CULTURE_TEXT_KEYWORDS)) {
            return PlaceCategory.CULTURE;
        }
        if (containsAny(text, EXPERIENCE_TEXT_KEYWORDS)) {
            return PlaceCategory.EXPERIENCE;
        }
        if (containsAny(text, SHOPPING_TEXT_KEYWORDS)) {
            return PlaceCategory.SHOPPING;
        }
        if (containsAny(text, NATURE_TEXT_KEYWORDS)) {
            return PlaceCategory.NATURE;
        }
        if (containsAny(text, FOOD_TEXT_KEYWORDS)) {
            return PlaceCategory.FOOD;
        }

        return PlaceCategory.LANDMARK;
    }

    private static boolean containsAny(String text, String[] keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static boolean looksLikeCastle(String name) {
        return name.endsWith("성") || name.contains(" 성 ");
    }

    private static String normalize(String value) {
        return safe(value).trim().toLowerCase(Locale.ROOT);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
