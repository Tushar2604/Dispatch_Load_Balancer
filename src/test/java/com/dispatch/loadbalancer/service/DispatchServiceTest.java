package com.dispatch.loadbalancer.service;

import com.dispatch.loadbalancer.dto.DispatchResponse;
import com.dispatch.loadbalancer.dto.VehicleDispatchPlan;
import com.dispatch.loadbalancer.model.Order;
import com.dispatch.loadbalancer.model.Priority;
import com.dispatch.loadbalancer.model.Vehicle;
import com.dispatch.loadbalancer.repository.OrderRepository;
import com.dispatch.loadbalancer.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DispatchServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private DistanceService distanceService;

    @InjectMocks
    private DispatchService dispatchService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGenerateDispatchPlan() {
        // Setup Vehicles
        Vehicle v1 = new Vehicle("V1", 100.0, 10.0, 10.0, "Loc1"); // Start at 10,10
        Vehicle v2 = new Vehicle("V2", 100.0, 20.0, 20.0, "Loc2"); // Start at 20,20

        // Setup Orders
        Order o1 = new Order("O1", 10.1, 10.1, "Addr1", 10.0, Priority.HIGH); // Near V1
        Order o2 = new Order("O2", 20.1, 20.1, "Addr2", 10.0, Priority.MEDIUM); // Near V2

        when(vehicleRepository.findAll()).thenReturn(Arrays.asList(v1, v2));
        when(orderRepository.findAll()).thenReturn(Arrays.asList(o1, o2));

        // Mock Distances
        // V1 -> O1 (Close)
        when(distanceService.calculateDistance(10.0, 10.0, 10.1, 10.1)).thenReturn(5.0);
        // V1 -> O2 (Far)
        when(distanceService.calculateDistance(10.0, 10.0, 20.1, 20.1)).thenReturn(100.0);
        
        // V2 -> O2 (Close)
        when(distanceService.calculateDistance(20.0, 20.0, 20.1, 20.1)).thenReturn(5.0);
        // V2 -> O1 (Far)
        when(distanceService.calculateDistance(20.0, 20.0, 10.1, 10.1)).thenReturn(100.0);

        // V1 (at O1) -> O2 (Far)
        when(distanceService.calculateDistance(10.1, 10.1, 20.1, 20.1)).thenReturn(95.0);


        DispatchResponse response = dispatchService.generateDispatchPlan();

        assertNotNull(response);
        assertEquals(2, response.getDispatchPlan().size());

        // Verify V1 gets O1
        VehicleDispatchPlan planV1 = response.getDispatchPlan().stream()
                .filter(p -> p.getVehicleId().equals("V1"))
                .findFirst().orElseThrow();
        assertEquals(1, planV1.getAssignedOrders().size());
        assertEquals("O1", planV1.getAssignedOrders().get(0).getOrderId());

        // Verify V2 gets O2
        VehicleDispatchPlan planV2 = response.getDispatchPlan().stream()
                .filter(p -> p.getVehicleId().equals("V2"))
                .findFirst().orElseThrow();
        assertEquals(1, planV2.getAssignedOrders().size());
        assertEquals("O2", planV2.getAssignedOrders().get(0).getOrderId());
    }

    @Test
    void testCapacityConstraint() {
         // Setup Vehicles
         Vehicle v1 = new Vehicle("V1", 10.0, 10.0, 10.0, "Loc1");
 
         // Setup Orders
         Order o1 = new Order("O1", 10.1, 10.1, "Addr1", 20.0, Priority.HIGH); // Too heavy
 
         when(vehicleRepository.findAll()).thenReturn(Collections.singletonList(v1));
         when(orderRepository.findAll()).thenReturn(Collections.singletonList(o1));
 
         DispatchResponse response = dispatchService.generateDispatchPlan();
 
         VehicleDispatchPlan planV1 = response.getDispatchPlan().get(0);
         assertEquals(0, planV1.getAssignedOrders().size());
         assertEquals(0.0, planV1.getTotalLoad());
    }
}
