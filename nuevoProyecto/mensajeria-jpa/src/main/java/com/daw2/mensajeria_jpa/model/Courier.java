
package com.daw2.mensajeria_jpa.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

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

    @Column(nullable = false, length = 50)
    private String city;

    @Column(nullable = false)
    private double rating; // Puntuación de 0.0 a 5.0

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 1. @OneToMany (Lado inverso)
    // cascade = ALL propaga persist/remove al guardar o borrar el Courier
    // orphanRemoval = true elimina de MySQL cualquier Delivery que se quite de esta lista
    @OneToMany(mappedBy = "courier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Delivery> deliveries = new ArrayList<>();

    // 2. @OneToOne (Lado inverso)
    @OneToOne(mappedBy = "courier", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private CourierLicense license;

    // 3. @ManyToMany (Lado propietario mediante tabla intermedia 'courier_zones')
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "courier_zones",
        joinColumns = @JoinColumn(name = "courier_id"),
        inverseJoinColumns = @JoinColumn(name = "zone_id")
    )
    private Set<DeliveryZone> zones = new HashSet<>();


    protected Courier() {
    }

    public Courier(String name, String email, VehicleType vehicleType, String city, double rating) {
        this.name = name;
        this.email = email;
        this.vehicleType = vehicleType;
        this.city = city;
        this.rating = rating;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    // --- MÉTODOS HELPER PARA SINCRONIZACIÓN BIDIRECCIONAL ---

    public void addDelivery(Delivery delivery) {
        deliveries.add(delivery);
        delivery.setCourier(this);
    }

    public void removeDelivery(Delivery delivery) {
        deliveries.remove(delivery);
        delivery.setCourier(null);
    }

    public void assignLicense(CourierLicense license) {
        if (license == null) {
            if (this.license != null) {
                this.license.setCourier(null);
            }
        } else {
            license.setCourier(this);
        }
        this.license = license;
    }

    public void addZone(DeliveryZone zone) {
        zones.add(zone);
        zone.getCouriers().add(this);
    }

    public void removeZone(DeliveryZone zone) {
        zones.remove(zone);
        zone.getCouriers().remove(this);
    }


    // Getters y Setters
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Delivery> getDeliveries() { return deliveries; }
    public CourierLicense getLicense() { return license; }
    public Set<DeliveryZone> getZones() { return zones; }

    @Override
    public String toString() {
        return "Courier{id=" + id + ", name='" + name + "', vehicleType=" + vehicleType +
               ", city='" + city + "', rating=" + rating + ", active=" + active + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Courier other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
