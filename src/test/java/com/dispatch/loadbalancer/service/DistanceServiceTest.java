package com.dispatch.loadbalancer.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DistanceServiceTest {

    private final DistanceService distanceService = new DistanceService();

    @Test
    void testCalculateDistance() {
        // Distance between Bangalore (12.9716, 77.5946) and Chennai (13.0827, 80.2707)
        // Approx 290 km
        double distance = distanceService.calculateDistance(12.9716, 77.5946, 13.0827, 80.2707);
        
        assertTrue(distance > 280 && distance < 300, "Distance should be around 290km");
    }

    @Test
    void testZeroDistance() {
        double distance = distanceService.calculateDistance(12.9716, 77.5946, 12.9716, 77.5946);
        assertEquals(0.0, distance, 0.01);
    }
}
