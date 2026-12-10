package com.daw2.mensajeria_jpa.dto;

import com.daw2.mensajeria_jpa.model.VehicleType;

// DTO de entrada: contiene únicamente los datos que el cliente puede enviar al dar de alta
public record CreateCourierRequest(
        String name,
        String email,
        VehicleType vehicleType
) {}
