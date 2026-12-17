package com.daw2.mensajeria_jpa.service;

import com.daw2.mensajeria_jpa.dto.CourierResponse;
import com.daw2.mensajeria_jpa.dto.CourierDetailResponse;
import com.daw2.mensajeria_jpa.model.Address;
import com.daw2.mensajeria_jpa.model.Courier;
import com.daw2.mensajeria_jpa.model.Delivery;
import com.daw2.mensajeria_jpa.model.VehicleType;
import com.daw2.mensajeria_jpa.repository.CourierRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourierService {

    private final CourierRepository courierRepository;

    public CourierService(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    // CREATE
    @Transactional
    public Courier create(String name, String email, VehicleType vehicleType,String city,Double rating) {
        Courier courier = new Courier(name, email, vehicleType, city, rating);
        return courierRepository.save(courier);
    }

    // READ (uno)
    @Transactional(readOnly = true)
    public Courier findById(Long id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mensajero no encontrado con id: " + id));
    }

    @Transactional(readOnly = true)
    public CourierDetailResponse getCourierDetails(Long id) {
        return CourierDetailResponse.fromEntity(findById(id));
    }

    // READ (todos)
    @Transactional(readOnly = true)
    public List<Courier> findAll() {
        return courierRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<String> getCourierDeliveryCountsNPlusOne() {
        return courierRepository.findAll().stream()
                .map(courier -> courier.getName() + ": " + courier.getDeliveries().size() + " deliveries")
                .toList();
    }

    // UPDATE clásico (veremos Dirty Checking en el punto 6)
    @Transactional
    public Courier updateVehicle(Long id, VehicleType newVehicle) {
        Courier courier = findById(id);
        courier.setVehicleType(newVehicle);
        return courierRepository.save(courier);
    }

    // DELETE
    @Transactional
    public void delete(Long id) {
        if (!courierRepository.existsById(id)) {
            throw new IllegalArgumentException("No se puede borrar. No existe id: " + id);
        }

        courierRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<CourierResponse> getCouriersPaginated(String city, int page, int size, String sortBy, String direction) {
        // 1. Configurar ordenación
        Sort sort = direction.equalsIgnoreCase("desc") 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();

        // 2. Crear Pageable (página, tamaño, orden)
        Pageable pageable = PageRequest.of(page, size, sort);

        // 3. Consultar y mapear Page<Courier> -> Page<CourierResponse>
        Page<Courier> courierPage = courierRepository.findByCity(city, pageable);
        
        return courierPage.map(CourierResponse::fromEntity);
    }


   // Método con transacción solo de lectura: al retornar, la sesión de Hibernate SE CIERRA
    @Transactional(readOnly = true)
    public Courier findCourierWithoutDeliveries(Long id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe id: " + id));
    }

    @Transactional
    public CourierDetailResponse addDelivery(Long courierId, String trackingCode, Address destinationAddress) {
        Courier courier = findById(courierId);
        courier.addDelivery(new Delivery(trackingCode, destinationAddress));
        return CourierDetailResponse.fromEntity(courier);
    }




}
