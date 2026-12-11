package com.daw2.mensajeria_jpa.service;

import com.daw2.mensajeria_jpa.model.Courier;
import com.daw2.mensajeria_jpa.model.VehicleType;
import com.daw2.mensajeria_jpa.repository.CourierRepository;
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

    // READ (todos)
    @Transactional(readOnly = true)
    public List<Courier> findAll() {
        return courierRepository.findAll();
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
}
