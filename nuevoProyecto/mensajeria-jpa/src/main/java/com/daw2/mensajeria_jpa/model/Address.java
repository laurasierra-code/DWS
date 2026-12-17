package com.daw2.mensajeria_jpa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class Address {
    @Column(name = "dest_street", nullable = false, length = 150)
    private String street;

    @Column(name = "dest_city", nullable = false, length = 60)
    private String city;

    @Column(name = "dest_zip_code", nullable = false, length = 10)
    private String zipCode;

    // Constructor vacío obligatorio para JPA
    protected Address() {
    }

    public Address(String street, String city, String zipCode) {
        this.street = street;
        this.city = city;
        this.zipCode = zipCode;
    }

    public String getStreet() { return street; }
    public String getCity() { return city; }
    public String getZipCode() { return zipCode; }

    // Al ser un Value Object sin ID, equals() y hashCode() sí comparan todos sus campos
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address other)) return false;
        return Objects.equals(street, other.street) &&
               Objects.equals(city, other.city) &&
               Objects.equals(zipCode, other.zipCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, city, zipCode);
    }

    @Override
    public String toString() {
        return street + ", " + city + " (" + zipCode + ")";
    }

}
