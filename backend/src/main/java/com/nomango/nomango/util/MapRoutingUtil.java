package com.nomango.nomango.util;

public class MapRoutingUtil {

    private static final double MIN_LAT = 33.0;
    private static final double MAX_LAT = 38.5;
    private static final double MIN_LNG = 124.0;
    private static final double MAX_LNG = 132.0;

    private static final double EARTH_RADIUS_KM = 6371.0;

    public static boolean isDomestic(double lat, double lng) {
        return (lat >= MIN_LAT && lat <= MAX_LAT)
                && (lng >= MIN_LNG && lng <= MAX_LNG);
    }

    public static String getDirectionUrl(String placeName, double lat, double lng) {
        if (isDomestic(lat, lng)) {
            return "https://map.kakao.com/link/to/"
                    + placeName + "," + lat + "," + lng;
        } else {
            return "https://www.google.com/maps/dir/?api=1&destination="
                    + lat + "," + lng;
        }
    }

    // 두 좌표 사이 거리(km) 계산
    public static double calculateDistanceKm(
            double lat1,
            double lng1,
            double lat2,
            double lng2
    ) {

        double latDistance = Math.toRadians(lat2 - lat1);
        double lngDistance = Math.toRadians(lng2 - lng1);

        double a =
                Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                        + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lngDistance / 2)
                        * Math.sin(lngDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}