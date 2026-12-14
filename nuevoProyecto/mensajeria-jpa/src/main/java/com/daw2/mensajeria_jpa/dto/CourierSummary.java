package com.daw2.mensajeria_jpa.dto;

import com.daw2.mensajeria_jpa.model.VehicleType;


public record CourierSummary(
        Long id,
        String name,
        String city,
        VehicleType vehicleType,
        double rating
) {}

