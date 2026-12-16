package com.daw2.mensajeria_jpa.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "delivery_zones")

public class DeliveryZone {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Clave natural de negocio inmutable (ej: "MAD-CENTRO", "BCN-NORTE")
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @ManyToMany(mappedBy = "zones")
    private Set<Courier> couriers = new HashSet<>();

    protected DeliveryZone() {
    }

    public DeliveryZone(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Set<Courier> getCouriers() { return couriers; }

    // Al disponer de una clave natural única ('code'), podemos usarla en equals/hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeliveryZone other)) return false;
        return Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

}
