package com.daw2.mensajeria_jpa.repository;

import com.daw2.mensajeria_jpa.model.Courier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourierRepository extends JpaRepository<Courier, Long> {
}
