package com.nomango.nomango.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Aggregated, anonymous, read-only home rankings. No raw user history is returned. */
@RestController
@RequestMapping("/api/home")
public class HomeRankingsController {
    private final JdbcTemplate jdbc;

    public HomeRankingsController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record CityRank(String code, String name, String countryName, long tripCount) {}
    public record HotPlace(long placeId, String name, String region, String address,
                           Double latitude, Double longitude, String countryCode,
                           String destinationCode, long engagementCount, long likeCount, long reviewCount) {}
    public record Rankings(List<CityRank> cities, List<HotPlace> hotPlaces, int windowDays) {}

    @GetMapping("/rankings")
    public Rankings rankings() {
        List<CityRank> cities = jdbc.query("""
                SELECT d.code, d.name, d.country_name, COUNT(t.id) AS trip_count
                FROM destination d
                INNER JOIN trip t ON TRIM(t.destination) = d.name
                GROUP BY d.id, d.code, d.name, d.country_name
                ORDER BY trip_count DESC, d.name ASC
                LIMIT 10
                """, (rs, row) -> new CityRank(
                rs.getString("code"), rs.getString("name"),
                rs.getString("country_name"), rs.getLong("trip_count")));
        // Last 30 calendar days, UTC: FAVORITES like events plus authored reviews.
        // Legacy records without timestamps are NOT retrospectively treated as recent.
        // There is no user history leak: only aggregate counts are returned.
        List<HotPlace> hotPlaces = jdbc.query("""
                SELECT p.id AS place_id, p.name, p.region, p.address, p.latitude, p.longitude,
                       d.country_code, d.code AS destination_code,
                       COALESCE(l.like_count, 0) AS like_count,
                       COALESCE(rv.review_count, 0) AS review_count,
                       COALESCE(l.like_count, 0) + COALESCE(rv.review_count, 0) AS engagement_count
                FROM place p
                LEFT JOIN destination d ON p.destination_id = d.id
                LEFT JOIN (
                    SELECT sp.place_id, COUNT(DISTINCT f.user_id) AS like_count
                    FROM saved_place sp
                    JOIN folder f ON sp.folder_id = f.id
                    WHERE f.system_type = 'FAVORITES'
                      AND sp.created_at >= UTC_TIMESTAMP() - INTERVAL 30 DAY
                    GROUP BY sp.place_id
                ) l ON l.place_id = p.id
                LEFT JOIN (
                    SELECT r.place_id, COUNT(r.id) AS review_count
                    FROM review r
                    WHERE r.created_at >= UTC_TIMESTAMP() - INTERVAL 30 DAY
                    GROUP BY r.place_id
                ) rv ON rv.place_id = p.id
                WHERE COALESCE(l.like_count, 0) + COALESCE(rv.review_count, 0) > 0
                ORDER BY engagement_count DESC, review_count DESC, p.id ASC
                LIMIT 7
                """, (rs, row) -> new HotPlace(
                rs.getLong("place_id"), rs.getString("name"), rs.getString("region"),
                rs.getString("address"), rs.getObject("latitude", Double.class),
                rs.getObject("longitude", Double.class), rs.getString("country_code"),
                rs.getString("destination_code"), rs.getLong("engagement_count"),
                rs.getLong("like_count"), rs.getLong("review_count")));
        return new Rankings(cities, hotPlaces, 30);
    }
}
