package org.example.util;

public class FareCalculator {
    private static final int EARTH_RADIUS_KM = 6371;

    // returns distance in km
    public static double haversine(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLng / 2)
                        * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    public static double basePrice(double lat1, double lng1, double lat2, double lng2) {
        double distanceKm = haversine(lat1, lng1, lat2, lng2);
        return 20 + (distanceKm * 12);
    }
}
