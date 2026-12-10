package com.daw2.mensajeria_jpa.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "couriers")
public class Courier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 20)
    private VehicleType vehicleType;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructor vacío obligatorio para JPA (protected evita instanciar objetos incompletos desde fuera)
    protected Courier() {
    }

    public Courier(String name, String email, VehicleType vehicleType) {
        this.name = name;
        this.email = email;
        this.vehicleType = vehicleType;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Courier{id=" + id + ", name='" + name + "', email='" + email +
               "', vehicleType=" + vehicleType + ", active=" + active + "}";
    }

    // Igualdad basada en clave natural inmutable o verificación segura del id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Courier other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        // Constante por clase para que el hash no cambie al pasar de Transient (id=null) a Managed (id=1)
        return getClass().hashCode();
    }
}

