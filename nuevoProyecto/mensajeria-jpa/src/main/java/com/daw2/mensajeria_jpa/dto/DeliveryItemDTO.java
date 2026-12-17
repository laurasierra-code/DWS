package com.daw2.mensajeria_jpa.dto;

import com.daw2.mensajeria_jpa.model.Address;
import com.daw2.mensajeria_jpa.model.DeliveryStatus;

public record DeliveryItemDTO(Long id, String trackingCode, Address
destinationAddress, DeliveryStatus status) {}

