package com.dispatch.loadbalancer.dto;

import com.dispatch.loadbalancer.model.Order;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class VehicleDispatchPlan {
    private String vehicleId;
    private double totalLoad;
    private String totalDistance; // e.g., "5 km"
    private List<Order> assignedOrders;
}
