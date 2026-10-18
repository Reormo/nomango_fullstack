package com.nomango.nomango.data;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DestinationModelSqlTest {

    private static final Pattern DESTINATION_ROW = Pattern.compile(
            "\\('([^']+)',\\s*'([^']+)',\\s*'([A-Z]{2})',\\s*'([^']+)',\\s*'(DOMESTIC|OVERSEAS)'\\)"
    );

    private static final Pattern PLACE_REGION = Pattern.compile(
            "^\\s*\\('((?:''|[^'])*)',",
            Pattern.MULTILINE
    );

    private static final Set<String> EXPECTED_DESTINATIONS = Set.of(
            "서울", "부산", "제주", "경주",
            "도쿄", "오사카", "홍콩",
            "방콕", "치앙마이",
            "다낭", "푸꾸옥",
            "마닐라", "세부",
            "뉴욕", "로스앤젤레스"
    );

    @Test
    void destination_시드는_현재_장소_지역_15개와_일대일로_대응한다()
            throws IOException {

        List<SeedDestination> destinations =
                parseDestinations(
                        readResource("/data/destination_model_migration.sql")
                );

        Set<String> placeRegions =
                parsePlaceRegions(
                        readResource("/data/places_insert.sql")
                );

        assertEquals(15, destinations.size());

        assertEquals(
                15,
                destinations.stream()
                        .map(SeedDestination::code)
                        .collect(Collectors.toSet())
                        .size()
        );

        assertEquals(
                15,
                destinations.stream()
                        .map(SeedDestination::name)
                        .collect(Collectors.toSet())
                        .size()
        );

        assertEquals(EXPECTED_DESTINATIONS, placeRegions);

        assertEquals(
                placeRegions,
                destinations.stream()
                        .map(SeedDestination::name)
                        .collect(Collectors.toSet())
        );

        assertEquals(
                Set.of("서울", "부산", "제주", "경주"),
                destinations.stream()
                        .filter(destination ->
                                destination.scope().equals("DOMESTIC")
                        )
                        .map(SeedDestination::name)
                        .collect(Collectors.toSet())
        );
    }

    @Test
    void destination_마이그레이션은_place_연결_컬럼과_FK를_포함한다()
            throws IOException {

        String sql =
                readResource("/data/destination_model_migration.sql");

        assertTrue(sql.contains("ADD COLUMN destination_id"));
        assertTrue(sql.contains("idx_place_destination_id"));
        assertTrue(sql.contains("CASE p.region"));
        assertTrue(sql.contains("FOREIGN KEY (destination_id)"));
        assertTrue(sql.contains("REFERENCES destination (id)"));
    }

    private String readResource(String path) throws IOException {
        try (InputStream input = getClass().getResourceAsStream(path)) {
            assertNotNull(
                    input,
                    "리소스를 찾을 수 없습니다: " + path
            );

            return new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }

    private List<SeedDestination> parseDestinations(String sql) {
        List<SeedDestination> destinations = new ArrayList<>();
        Matcher matcher = DESTINATION_ROW.matcher(sql);

        while (matcher.find()) {
            destinations.add(
                    new SeedDestination(
                            matcher.group(1),
                            matcher.group(2),
                            matcher.group(3),
                            matcher.group(4),
                            matcher.group(5)
                    )
            );
        }

        return destinations;
    }

    private Set<String> parsePlaceRegions(String sql) {
        Set<String> regions = new HashSet<>();
        Matcher matcher = PLACE_REGION.matcher(sql);

        while (matcher.find()) {
            regions.add(
                    matcher.group(1).replace("''", "'")
            );
        }

        return regions;
    }

    private record SeedDestination(
            String code,
            String name,
            String countryCode,
            String countryName,
            String scope
    ) {
    }
}