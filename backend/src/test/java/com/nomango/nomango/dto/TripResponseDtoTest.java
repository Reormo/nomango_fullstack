package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TripResponseDtoTest {

    private Trip trip(String city, Double latitude, Double longitude) {
        User owner = User.builder()
                .email("owner@example.com")
                .password("encoded")
                .nickname("owner")
                .build();
        Trip trip = new Trip(owner, city + " 여행", city,
                LocalDate.of(2026, 10, 26), LocalDate.of(2026, 10, 29),
                latitude, longitude);
        ReflectionTestUtils.setField(trip, "id", 123L);
        return trip;
    }

    @Test
    void 생성_직후_좌표가_없는_여행도_정상적으로_응답한다() {
        TripResponseDto response = assertDoesNotThrow(
                () -> new TripResponseDto(trip("홍콩", null, null)));
        assertEquals(123L, response.getId());
        assertEquals("홍콩 여행", response.getTitle());
        assertEquals("홍콩", response.getDestination());
        assertEquals(LocalDate.of(2026, 10, 26), response.getStartDate());
        assertEquals(LocalDate.of(2026, 10, 29), response.getEndDate());
        assertNull(response.getLatitude());
        assertNull(response.getLongitude());
        assertNull(response.getMapType());
        assertNull(response.getRouteUrl());
    }

    @Test
    void 좌표_한쪽만_누락되어도_가짜_지도_주소를_반환하지_않는다() {
        TripResponseDto missingLongitude = assertDoesNotThrow(
                () -> new TripResponseDto(trip("홍콩", 22.3193, null)));
        TripResponseDto missingLatitude = assertDoesNotThrow(
                () -> new TripResponseDto(trip("홍콩", null, 114.1694)));
        assertNull(missingLongitude.getMapType());
        assertNull(missingLongitude.getRouteUrl());
        assertNull(missingLatitude.getMapType());
        assertNull(missingLatitude.getRouteUrl());
    }

    @Test
    void 국내_실제_좌표가_있으면_기존_카카오_지도_링크를_유지한다() {
        TripResponseDto response = new TripResponseDto(trip("서울", 37.5665, 126.9780));
        assertEquals(Double.valueOf(37.5665), response.getLatitude());
        assertEquals(Double.valueOf(126.9780), response.getLongitude());
        assertEquals("KAKAO", response.getMapType());
        assertTrue(response.getRouteUrl().startsWith("https://map.kakao.com/link/to/"));
    }

    @Test
    void 해외_실제_좌표가_있으면_기존_구글_지도_링크를_유지한다() {
        TripResponseDto response = new TripResponseDto(trip("홍콩", 22.3193, 114.1694));
        assertEquals("GOOGLE", response.getMapType());
        assertTrue(response.getRouteUrl().startsWith("https://www.google.com/maps/dir/"));
        assertTrue(response.getRouteUrl().contains("22.3193,114.1694"));
    }
}
