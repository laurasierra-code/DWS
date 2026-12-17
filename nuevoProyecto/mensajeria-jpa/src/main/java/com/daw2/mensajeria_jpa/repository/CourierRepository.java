package com.daw2.mensajeria_jpa.repository;

import com.daw2.mensajeria_jpa.dto.CourierSummary;
import com.daw2.mensajeria_jpa.model.Courier;
import com.daw2.mensajeria_jpa.model.VehicleType;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface CourierRepository extends JpaRepository<Courier, Long> {

    @Query("SELECT c FROM Courier c LEFT JOIN FETCH c.deliveries")
    List<Courier> findAllWithDeliveriesJoinFetch();

    @EntityGraph(attributePaths = "deliveries")
    @Query("SELECT c FROM Courier c")
    List<Courier> findAllWithDeliveriesEntityGraph();

    // 1. Buscar por email exacto
    Optional<Courier> findByEmail(String email);;

    // 2. Filtrar por vehículo y si está activo (AND)
    List<Courier> findByVehicleTypeAndActiveTrue(VehicleType vehicle);
   
    // 3. Buscar por ciudad (ignorando mayúsculas/minúsculas)
    List<Courier> findByCityIgnoreCase(String city);
    // 4. Búsqueda parcial por nombre (LIKE %texto%)
    List<Courier> findByNameContainingIgnoreCase(String partialName);

    // 5. Mensajeros con valoración superior a un umbral en una ciudad específica
    List<Courier> findByCityAndRatingGreaterThanEqual(String city, double minRating);
    // 6. Comprobar existencia por email
    boolean existsByEmail(String email);

    // 7. Contar mensajeros activos de un tipo de vehículo
    long countByVehicleTypeAndActiveTrue(VehicleType vehicleType);
    // 8. Obtener los 3 mensajeros mejor valorados de una ciudad
    List<Courier> findTop3ByCityAndActiveTrueOrderByRatingDesc(String city);

    // 1. JPQL: Consulta sobre Entidad 'Courier' y su propiedad 'rating'
    @Query("SELECT c FROM Courier c WHERE c.active = true AND c.rating >= :minRating ORDER BY c.rating DESC")
    List<Courier> findEliteCouriers(@Param("minRating") double minRating);

    // 2. JPQL con Proyección directa a un DTO (Record)
    @Query("""
        SELECT new com.daw2.mensajeria_jpa.dto.CourierSummary(c.id, c.name, c.city, c.vehicleType, c.rating)
        FROM Courier c
        WHERE c.city = :city AND c.active = true
    """)
    List<CourierSummary> findSummariesByCity(@Param("city") String city);

    // 3. SQL Nativo: Consulta directa a la tabla 'couriers' usando sintaxis de MySQL
    @Query(value = """
        SELECT * FROM couriers 
        WHERE active = true 
          AND vehicle_type = :vehicleType 
          AND rating >= :minRating 
        ORDER BY RAND() 
        LIMIT :limite
    """, nativeQuery = true)
    List<Courier> findRandomAvailableCouriers(
            @Param("vehicleType") String vehicleType,
            @Param("minRating") double minRating,
            @Param("limite") int limite
    );

    // 4. Operación de actualización masiva (Bulk Update) en JPQL
    @Modifying
    @Query("UPDATE Courier c SET c.active = false WHERE c.rating < :minRating AND c.active = true")
    int deactivateLowRatedCouriers(@Param("minRating") double minRating);

    // Paginación con métodos derivados
    Page<Courier> findByCity(String city, Pageable pageable);

    // Paginación con JPQL
    @Query("SELECT c FROM Courier c WHERE c.active = :active")
    Page<Courier> findByActiveStatus(@Param("active") boolean active, Pageable pageable);

    // Paginación eficiente con Slice (evita el COUNT)
    Slice<Courier> findSliceByCity(String city, Pageable pageable);


}
