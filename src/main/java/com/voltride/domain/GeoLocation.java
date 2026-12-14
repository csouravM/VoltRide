package com.voltride.domain;

public record GeoLocation(double latitude, double longitude) {

    public GeoLocation {
        if (!isValidCoordinate(latitude, longitude)) {
            throw new IllegalArgumentException(
                    "Invalid coordinates: lat= " + latitude + ", lon= " + longitude);
        }
        latitude = (latitude == 0.0) ? 0.0 : latitude;
        longitude = (longitude == 0.0) ? 0.0 : longitude;
    }

    private static boolean isValidCoordinate(double latitude, double longitude) {
        return !Double.isNaN(latitude)
                && !Double.isNaN(longitude)
                && latitude >= -90.0 && latitude <= 90.0
                && longitude >= -180.0 && longitude <= 180.0;
    }

}
