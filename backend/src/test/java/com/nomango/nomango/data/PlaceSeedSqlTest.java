package com.nomango.nomango.data;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlaceSeedSqlTest {

    private static final Pattern PLACE_ROW = Pattern.compile(
            "\\('((?:''|[^'])*)',\\s*'((?:''|[^'])*)',\\s*'([^']+)',\\s*"
                    + "'((?:''|[^'])*)',\\s*'((?:''|[^'])*)',\\s*"
                    + "(-?\\d+(?:\\.\\d+)?),\\s*(-?\\d+(?:\\.\\d+)?),\\s*'([^']+)'\\)"
    );
    private static final Set<String> THEMES = Set.of("ACTIVITY", "FOOD", "HEALING", "PHOTO");
    private static final Set<String> PLACE_CATEGORIES = Set.of("LANDMARK", "CULTURE", "NATURE", "FOOD", "SHOPPING", "EXPERIENCE", "STAY");

    @Test
    void 장소_시드의_모든_행이_일관된_형식과_유효한_좌표를_가진다() throws IOException {
        String sql = readSeedSql();
        List<SeedPlace> places = parsePlaces(sql);
        long tupleLineCount = sql.lines()
                .map(String::stripLeading)
                .filter(line -> line.startsWith("('"))
                .count();

        assertEquals(tupleLineCount, places.size(), "파싱되지 않은 INSERT 행이 있습니다.");
        assertEquals(600, places.size(), "추천 장소 시드는 정확히 600개여야 합니다.");
        assertEquals(100L, places.stream().filter(place -> place.region().equals("서울")).count(), "서울 장소는 정확히 100개여야 합니다.");
        assertEquals(100L, places.stream().filter(place -> place.region().equals("도쿄")).count(), "도쿄 장소는 정확히 100개여야 합니다.");
        assertEquals(100L, places.stream().filter(place -> place.region().equals("홍콩")).count(), "홍콩 장소는 정확히 100개여야 합니다.");

        Set<String> uniqueRegionAndNames = new HashSet<>();
        for (SeedPlace place : places) {
            assertFalse(place.region().isBlank());
            assertFalse(place.name().isBlank());
            assertFalse(place.description().isBlank());
            assertFalse(place.address().isBlank());
            assertTrue(THEMES.contains(place.theme()), "허용되지 않은 테마: " + place.theme());
            assertTrue(PLACE_CATEGORIES.contains(place.placeCategory()), "허용되지 않은 장소 카테고리: " + place.placeCategory());
            assertTrue(place.latitude() >= -90.0 && place.latitude() <= 90.0,
                    "위도 범위 오류: " + place.name());
            assertTrue(place.longitude() >= -180.0 && place.longitude() <= 180.0,
                    "경도 범위 오류: " + place.name());
            assertTrue(uniqueRegionAndNames.add(place.region() + "\u0000" + place.name()),
                    "같은 지역에 중복된 장소 이름: " + place.region() + " / " + place.name());
        }
    }

    @Test
    void 도쿄_시드는_폐업_장소를_제외하고_최종_장소_카테고리를_반영한다() throws IOException {
        Map<String, SeedPlace> tokyoPlaces = parsePlaces(readSeedSql()).stream()
                .filter(place -> place.region().equals("도쿄"))
                .collect(Collectors.toMap(SeedPlace::name, Function.identity()));

        assertFalse(tokyoPlaces.containsKey("오에도 온천 모노가타리"));
        assertFalse(tokyoPlaces.containsKey("셔틀 도쿄 시티 호텔"));
        assertEquals("STAY", requirePlace(tokyoPlaces, "호텔 친잔소 도쿄").placeCategory());
        assertEquals("EXPERIENCE", requirePlace(tokyoPlaces, "도쿄 토요스 만요클럽").placeCategory());
        assertEquals("LANDMARK", requirePlace(tokyoPlaces, "도쿄 도청 전망대").placeCategory());
        assertEquals("NATURE", requirePlace(tokyoPlaces, "이노카시라 온시 공원").placeCategory());
        assertEquals("SHOPPING", requirePlace(tokyoPlaces, "시부야 파르코").placeCategory());
        assertEquals("EXPERIENCE", requirePlace(tokyoPlaces, "맥셀 아쿠아 파크 시나가와").placeCategory());
        assertEquals("SHOPPING", requirePlace(tokyoPlaces, "긴자 식스").placeCategory());
        assertEquals("NATURE", requirePlace(tokyoPlaces, "오다이바 해변공원").placeCategory());
    }

    private SeedPlace requirePlace(Map<String, SeedPlace> places, String name) {
        SeedPlace place = places.get(name);
        assertNotNull(place, "필수 장소가 없습니다: " + name);
        return place;
    }

    private String readSeedSql() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/data/places_insert.sql")) {
            assertNotNull(input, "장소 시드 SQL을 찾을 수 없습니다.");
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private List<SeedPlace> parsePlaces(String sql) {
        List<SeedPlace> places = new ArrayList<>();
        Matcher matcher = PLACE_ROW.matcher(sql);
        while (matcher.find()) {
            places.add(new SeedPlace(
                    unescape(matcher.group(1)),
                    unescape(matcher.group(2)),
                    matcher.group(3),
                    unescape(matcher.group(4)),
                    unescape(matcher.group(5)),
                    Double.parseDouble(matcher.group(6)),
                    Double.parseDouble(matcher.group(7)),
                    matcher.group(8)
            ));
        }
        return places;
    }

    private String unescape(String value) {
        return value.replace("''", "'");
    }

    private record SeedPlace(
            String region,
            String name,
            String theme,
            String description,
            String address,
            double latitude,
            double longitude,
            String placeCategory
    ) {
    }
}
