package com.dispatch.loadbalancer.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class VehicleRequest {
    private List<VehicleItem> vehicles;

    @Data
    public static class VehicleItem {
        @NotNull
        private String vehicleId;
        @NotNull
        private Double capacity;
        @NotNull
        private Double currentLatitude;
        @NotNull
        private Double currentLongitude;
        private String currentAddress;
    }
}
