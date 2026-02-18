package com.dispatch.loadbalancer.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {

    @Id
    private String vehicleId;

    private Double capacity;
    private Double currentLatitude;
    private Double currentLongitude;
    private String currentAddress;
}
