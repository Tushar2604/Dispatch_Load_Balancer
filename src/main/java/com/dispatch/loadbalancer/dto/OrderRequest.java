package com.dispatch.loadbalancer.dto;

import com.dispatch.loadbalancer.model.Priority;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class OrderRequest {
    private List<OrderItem> orders;

    @Data
    public static class OrderItem {
        @NotNull
        private String orderId;
        @NotNull
        private Double latitude;
        @NotNull
        private Double longitude;
        private String address;
        @NotNull
        private Double packageWeight;
        @NotNull
        private Priority priority;
    }
}
