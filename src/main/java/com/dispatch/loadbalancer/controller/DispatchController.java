package com.dispatch.loadbalancer.controller;

import com.dispatch.loadbalancer.dto.DispatchResponse;
import com.dispatch.loadbalancer.dto.OrderRequest;
import com.dispatch.loadbalancer.dto.VehicleRequest;
import com.dispatch.loadbalancer.model.Order;
import com.dispatch.loadbalancer.model.Vehicle;
import com.dispatch.loadbalancer.repository.OrderRepository;
import com.dispatch.loadbalancer.repository.VehicleRepository;
import com.dispatch.loadbalancer.service.DispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dispatch")
@RequiredArgsConstructor
public class DispatchController {

    private final OrderRepository orderRepository;
    private final VehicleRepository vehicleRepository;
    private final DispatchService dispatchService;

    @PostMapping("/orders")
    public ResponseEntity<Map<String, String>> addOrders(@jakarta.validation.Valid @RequestBody OrderRequest request) {
        List<Order> orders = request.getOrders().stream().map(dto -> {
            Order order = new Order();
            order.setOrderId(dto.getOrderId());
            order.setLatitude(dto.getLatitude());
            order.setLongitude(dto.getLongitude());
            order.setAddress(dto.getAddress());
            order.setPackageWeight(dto.getPackageWeight());
            order.setPriority(dto.getPriority());
            return order;
        }).collect(Collectors.toList());

        orderRepository.saveAll(orders);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Delivery orders accepted.");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/vehicles")
    public ResponseEntity<Map<String, String>> addVehicles(@jakarta.validation.Valid @RequestBody VehicleRequest request) {
        List<Vehicle> vehicles = request.getVehicles().stream().map(dto -> {
            Vehicle vehicle = new Vehicle();
            vehicle.setVehicleId(dto.getVehicleId());
            vehicle.setCapacity(dto.getCapacity());
            vehicle.setCurrentLatitude(dto.getCurrentLatitude());
            vehicle.setCurrentLongitude(dto.getCurrentLongitude());
            vehicle.setCurrentAddress(dto.getCurrentAddress());
            return vehicle;
        }).collect(Collectors.toList());

        vehicleRepository.saveAll(vehicles);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Vehicle details accepted.");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/plan")
    public ResponseEntity<DispatchResponse> getDispatchPlan() {
        DispatchResponse plan = dispatchService.generateDispatchPlan();
        return ResponseEntity.ok(plan);
    }
}
