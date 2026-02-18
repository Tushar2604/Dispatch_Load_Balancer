package com.dispatch.loadbalancer.service;

import com.dispatch.loadbalancer.dto.DispatchResponse;
import com.dispatch.loadbalancer.dto.VehicleDispatchPlan;
import com.dispatch.loadbalancer.model.Order;
import com.dispatch.loadbalancer.model.Priority;
import com.dispatch.loadbalancer.model.Vehicle;
import com.dispatch.loadbalancer.repository.OrderRepository;
import com.dispatch.loadbalancer.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DispatchService {

    private final OrderRepository orderRepository;
    private final VehicleRepository vehicleRepository;
    private final DistanceService distanceService;

    public DispatchResponse generateDispatchPlan() {
        List<Order> orders = orderRepository.findAll();
        List<Vehicle> vehicles = vehicleRepository.findAll();

        // Sort orders by Priority (HIGH > MEDIUM > LOW)
        orders.sort(Comparator.comparing(Order::getPriority));

        // State tracking classes
        class VehicleState {
            final Vehicle vehicle;
            double currentLoad = 0;
            double totalDistance = 0;
            double currentLat;
            double currentLon;
            List<Order> assignedOrders = new ArrayList<>();

            VehicleState(Vehicle vehicle) {
                this.vehicle = vehicle;
                this.currentLat = vehicle.getCurrentLatitude();
                this.currentLon = vehicle.getCurrentLongitude();
            }

            boolean canCarry(double weight) {
                return currentLoad + weight <= vehicle.getCapacity();
            }

            void addOrder(Order order, double distance) {
                this.assignedOrders.add(order);
                this.currentLoad += order.getPackageWeight();
                this.totalDistance += distance;
                this.currentLat = order.getLatitude();
                this.currentLon = order.getLongitude();
            }
        }

        List<VehicleState> vehicleStates = vehicles.stream()
                .map(VehicleState::new)
                .collect(Collectors.toList());

        for (Order order : orders) {
            VehicleState bestVehicle = null;
            double minDistance = Double.MAX_VALUE;

            for (VehicleState vState : vehicleStates) {
                if (vState.canCarry(order.getPackageWeight())) {
                    double dist = distanceService.calculateDistance(
                            vState.currentLat, vState.currentLon,
                            order.getLatitude(), order.getLongitude()
                    );

                    if (dist < minDistance) {
                        minDistance = dist;
                        bestVehicle = vState;
                    }
                }
            }

            if (bestVehicle != null) {
                bestVehicle.addOrder(order, minDistance);
            } else {
                log.warn("Could not assign order: {} (Reason: Capacity or No Vehicle)", order.getOrderId());
            }
        }

        List<VehicleDispatchPlan> plans = vehicleStates.stream()
                .map(vState -> VehicleDispatchPlan.builder()
                        .vehicleId(vState.vehicle.getVehicleId())
                        .totalLoad(vState.currentLoad)
                        .totalDistance(String.format("%.2f km", vState.totalDistance))
                        .assignedOrders(vState.assignedOrders)
                        .build())
                .collect(Collectors.toList());

        return new DispatchResponse(plans);
    }
}
