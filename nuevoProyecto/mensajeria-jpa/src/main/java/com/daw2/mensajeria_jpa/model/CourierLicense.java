package com.daw2.mensajeria_jpa.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "courier_licenses")

public class CourierLicense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "license_number", nullable = false, unique = true, length = 30)
    private String licenseNumber;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    // LADO PROPIETARIO del 1:1 -> FK única en 'courier_licenses'
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "courier_id", nullable = false, unique = true)
    private Courier courier;

    protected CourierLicense() {
    }

    public CourierLicense(String licenseNumber, LocalDate expirationDate) {
        this.licenseNumber = licenseNumber;
        this.expirationDate = expirationDate;
    }

    public Long getId() { return id; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }
    public Courier getCourier() { return courier; }

    void setCourier(Courier courier) {
        this.courier = courier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CourierLicense other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
