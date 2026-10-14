package com.nomango.nomango.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapRoutingUtilTest {

    @Test
    void 같은_좌표의_거리는_0이다() {
        double distance = MapRoutingUtil.calculateDistanceKm(
                37.5665,
                126.9780,
                37.5665,
                126.9780
        );

        assertEquals(0.0, distance, 0.0001);
    }

    @Test
    void 서울과_부산의_직선거리는_합리적인_범위다() {
        double distance = MapRoutingUtil.calculateDistanceKm(
                37.5665,
                126.9780,
                35.1796,
                129.0756
        );

        assertTrue(distance > 300.0);
        assertTrue(distance < 350.0);
    }

    @Test
    void 국내외_좌표를_구분한다() {
        assertTrue(MapRoutingUtil.isDomestic(37.5665, 126.9780));
        assertFalse(MapRoutingUtil.isDomestic(35.6762, 139.6503));
    }
}
