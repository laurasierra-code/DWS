package com.daw2.mensajeria_jpa.dto;

import com.daw2.mensajeria_jpa.model.Courier;
import com.daw2.mensajeria_jpa.model.DeliveryStatus;
import java.util.List;

public record CourierDetailResponse(
        Long id,
        String name,
        String city,
        List<DeliveryItemDTO> deliveries
) {
    public static CourierDetailResponse fromEntity(Courier courier) {
        List<DeliveryItemDTO> items = courier.getDeliveries().stream()
                .map(d -> new DeliveryItemDTO(d.getId(), d.getTrackingCode(),
                        d.getDestinationAddress().toString(), d.getStatus()))
                .toList();
        return new CourierDetailResponse(courier.getId(), courier.getName(), courier.getCity(), items);
    }

    public record DeliveryItemDTO(Long id, String trackingCode, String destinationAddress, DeliveryStatus status) {
    }
}

