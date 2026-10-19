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
                           String destinationCode, long visitorCount) {}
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
        // RecentPlace.viewedAt exists today. SavedPlace has no creation timestamp,
        // so a "last 30 days saved" claim would be misleading. Rank recorded viewers instead.
        List<HotPlace> hotPlaces = jdbc.query("""
                SELECT p.id AS place_id, p.name, p.region, p.address, p.latitude, p.longitude,
                       d.country_code, d.code AS destination_code,
                       COUNT(DISTINCT rp.user_id) AS visitor_count
                FROM recent_place rp
                JOIN place p ON rp.place_id = p.id
                LEFT JOIN destination d ON p.destination_id = d.id
                WHERE rp.viewed_at >= DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 30 DAY)
                  AND rp.user_id IS NOT NULL
                GROUP BY p.id, p.name, p.region, p.address, p.latitude, p.longitude,
                         d.country_code, d.code
                ORDER BY visitor_count DESC, MAX(rp.viewed_at) DESC, p.id ASC
                LIMIT 7
                """, (rs, row) -> new HotPlace(
                rs.getLong("place_id"), rs.getString("name"), rs.getString("region"),
                rs.getString("address"), rs.getObject("latitude", Double.class),
                rs.getObject("longitude", Double.class), rs.getString("country_code"),
                rs.getString("destination_code"), rs.getLong("visitor_count")));
        return new Rankings(cities, hotPlaces, 30);
    }
}
