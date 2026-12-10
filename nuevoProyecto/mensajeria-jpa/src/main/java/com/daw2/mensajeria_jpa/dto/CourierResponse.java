package com.daw2.mensajeria_jpa.dto;

import com.daw2.mensajeria_jpa.model.Courier;
import com.daw2.mensajeria_jpa.model.VehicleType;

// DTO de salida: expone únicamente la información segura hacia el exterior
public record CourierResponse(
        Long id,
        String name,
        VehicleType vehicleType,
        boolean active
) {
    // Método de fábrica para transformar Entity -> DTO dentro de la capa @Service
    public static CourierResponse fromEntity(Courier courier) {
        return new CourierResponse(
                courier.getId(),
                courier.getName(),
                courier.getVehicleType(),
                courier.isActive()
        );
    }
}
