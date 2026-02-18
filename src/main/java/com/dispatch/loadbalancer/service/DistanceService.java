package com.dispatch.loadbalancer.service;

import org.springframework.stereotype.Service;

@Service
public class DistanceService {

    private static final int EARTH_RADIUS_KM = 6371;

    /**
     * Calculate distance between two points in latitude and longitude using Haversine formula.
     *
     * @param lat1 Latitude of start point
     * @param lon1 Longitude of start point
     * @param lat2 Latitude of end point
     * @param lon2 Longitude of end point
     * @return Distance in Kilometers
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
