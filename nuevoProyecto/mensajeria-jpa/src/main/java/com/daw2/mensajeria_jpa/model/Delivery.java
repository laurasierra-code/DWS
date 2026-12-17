package com.daw2.mensajeria_jpa.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad que representa una entrega en el sistema de mensajería.
 */
@Entity // entidad JPA que se mapea a la tabla 'deliveries' de la base de datos
@Table(name = "deliveries")

public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_code", nullable = false, unique = true, length = 30)
    private String trackingCode;

   

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "street", column = @Column(name = "origin_street", nullable = true)),
            @AttributeOverride(name = "city", column = @Column(name = "origin_city", nullable = true)),
            @AttributeOverride(name = "zipCode", column = @Column(name = "origin_zip", nullable = true))
    })
    private Address originAddress;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "street", column = @Column(name = "dest_street", nullable = false)),
            @AttributeOverride(name = "city", column = @Column(name = "dest_city", nullable = false)),
            @AttributeOverride(name = "zipCode", column = @Column(name = "dest_zip", nullable = false))
    })
    private Address destinationAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeliveryStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // LADO PROPIETARIO: contiene la FK 'courier_id' en la tabla 'deliveries'
    // IMPORTANTE: Cambiamos el fetch por defecto (EAGER) a LAZY por rendimiento
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "courier_id", nullable = false)
    private Courier courier; // clave foránea que apunta al mensajero que realiza la entrega

    protected Delivery() {
    }

    public Delivery(String trackingCode, Address destinationAddress) {
        this(trackingCode, destinationAddress, null);
    }

    public Delivery(String trackingCode, Address destinationAddress, Address originAddress) {
        this.trackingCode = trackingCode;
        this.destinationAddress = destinationAddress;
        this.originAddress = originAddress;
        this.status = DeliveryStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    } // no hay setter para id porque es autogenerado por la base de datos

    public String getTrackingCode() {
        return trackingCode;
    }

    public void setTrackingCode(String trackingCode) {
        this.trackingCode = trackingCode;
    }

    public Address getDestinationAddress() {
        return destinationAddress;
    }

    public void setDestinationAddress(Address destinationAddress) {
        this.destinationAddress = destinationAddress;
    }

    public Address getOriginAddress() {
        return originAddress;
    }

    public void setOriginAddress(Address originAddress) {
        this.originAddress = originAddress;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Courier getCourier() {
        return courier;
    }

    // Package-private: pensado para invocarse desde Courier.addDelivery()
    void setCourier(Courier courier) {
        this.courier = courier;
    }

    @Override
    public String toString() {
        // Nunca imprimimos el objeto 'courier' completo para evitar bucles infinitos o
        // LazyInitializationException
        return "Delivery{id=" + id + ", trackingCode='" + trackingCode +
                "', status=" + status + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Delivery other))
            return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
