package com.nomango.nomango.util;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;

import java.util.Locale;

public final class PlaceCategoryClassifier {

    private static final String[] FOOD_NAME_KEYWORDS = {
            "카페", "레스토랑", "식당", "푸드", "펍", "바 ", "bar "
    };

    private static final String[] CULTURE_KEYWORDS = {
            "박물관", "미술관", "궁", "사찰", "사원", "신궁", "신사", "성당",
            "수도원", "요새", "유적", "고궁", "문화유산", "museum", "gallery",
            "temple", "shrine", "cathedral", "fortress", "palace"
    };

    private static final String[] SHOPPING_KEYWORDS = {
            "쇼핑", "아울렛", "백화점", "마켓", "시장", "상점가", "쇼핑몰",
            "mall", "market", "outlet"
    };

    private static final String[] EXPERIENCE_KEYWORDS = {
            "테마파크", "놀이공원", "수족관", "아쿠아리움", "동물원", "케이블카",
            "관람차", "워터파크", "사파리", "스튜디오 투어", "레이싱", "루지",
            "패러세일링", "호핑투어", "atv", "쿠킹 클래스", "체험", "경마장",
            "유람선", "크루즈", "트램", "skywalk", "스카이워크"
    };

    private static final String[] NATURE_KEYWORDS = {
            "국립공원", "공원", "해수욕장", "해변", "비치", "숲", "산 ", "산(", "산)",
            "호수", "폭포", "정원", "식물원", "수목원", "섬", "저수지", "계곡",
            "습지", "오름", "자연공원", "해안", "beach", "park", "garden",
            "forest", "lake", "waterfall", "island"
    };

    private PlaceCategoryClassifier() {
    }

    public static PlaceCategory classify(Place place) {
        if (place == null) {
            return PlaceCategory.LANDMARK;
        }

        String placeType = normalize(place.getPlaceType());
        if ("restaurant".equals(placeType)) {
            return PlaceCategory.FOOD;
        }
        if ("hotel".equals(placeType)) {
            return PlaceCategory.STAY;
        }

        String name = normalize(place.getName());
        String text = normalize(
                safe(place.getName()) + " "
                        + safe(place.getDescription()) + " "
                        + safe(place.getAddress())
        );

        if (containsAny(name, FOOD_NAME_KEYWORDS)) {
            return PlaceCategory.FOOD;
        }

        if (containsAny(name, CULTURE_KEYWORDS) || looksLikeCastle(name)) {
            return PlaceCategory.CULTURE;
        }

        if (containsAny(text, SHOPPING_KEYWORDS)) {
            return PlaceCategory.SHOPPING;
        }

        if (containsAny(text, EXPERIENCE_KEYWORDS)) {
            return PlaceCategory.EXPERIENCE;
        }

        if (containsAny(text, NATURE_KEYWORDS)) {
            return PlaceCategory.NATURE;
        }

        if (containsAny(text, CULTURE_KEYWORDS)) {
            return PlaceCategory.CULTURE;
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
