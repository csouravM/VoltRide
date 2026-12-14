package com.voltride.util;

import com.voltride.domain.GeoLocation;

public final class DistanceCalculator {
    private static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceCalculator() {
    }

    public static double calculateDistance(GeoLocation source, GeoLocation destination) {

        if (source == null || destination == null) {
            throw new IllegalArgumentException("Source and destination must not be null");
        }

        double lat1 = Math.toRadians(source.latitude());
        double lat2 = Math.toRadians(destination.latitude());

        double deltaLat = lat2 - lat1;
        double deltaLon = Math.toRadians(destination.longitude() - source.longitude());

        double a = Math.pow(Math.sin(deltaLat / 2), 2) + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(deltaLon / 2), 2);

        a = Math.clamp(a, 0.0, 1.0);

        double haversineCentralAngle = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * haversineCentralAngle;
    }
}
