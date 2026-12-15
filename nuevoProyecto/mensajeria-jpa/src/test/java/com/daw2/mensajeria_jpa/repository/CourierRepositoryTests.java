package com.daw2.mensajeria_jpa.repository;

import com.daw2.mensajeria_jpa.dto.CourierSummary;
import com.daw2.mensajeria_jpa.model.Courier;
import com.daw2.mensajeria_jpa.model.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class CourierRepositoryTests {

    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Courier courier1;
    private Courier courier2;
    private Courier courier3;

    @BeforeEach
    void setUp() {
        courier1 = new Courier("Carlos Ruiz", "carlos@mail.com", VehicleType.MOTORCYCLE, "Madrid", 4.8);
        courier2 = new Courier("Marta Gómez", "marta@mail.com", VehicleType.BIKE, "Madrid", 4.2);
        courier3 = new Courier("Pedro Sanz", "pedro@mail.com", VehicleType.VAN, "Barcelona", 4.9);

        entityManager.persist(courier1);
        entityManager.persist(courier2);
        entityManager.persist(courier3);
        entityManager.flush(); //fuerza la escritura en H2, obliga a que esté en la base de datos
    }

    @Test
    void testFindByEmail_RetornaCourierCorrecto() {
        Optional<Courier> encontrado = courierRepository.findByEmail("carlos@mail.com");

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getName()).isEqualTo("Carlos Ruiz");
        assertThat(encontrado.get().getCity()).isEqualTo("Madrid");
    }

    @Test
    void testFindByCityAndRatingGreaterThanEqual_FiltroCombinado() {
        List<Courier> madrilenosTop = courierRepository.findByCityAndRatingGreaterThanEqual("Madrid", 4.5);

        assertThat(madrilenosTop).hasSize(1);
        assertThat(madrilenosTop.get(0).getName()).isEqualTo("Carlos Ruiz");
    }

    @Test
    void testFindEliteCouriers_JPQLCustomQuery() {
        List<Courier> elite = courierRepository.findEliteCouriers(4.5);

        assertThat(elite).hasSize(2);
        assertThat(elite.get(0).getRating()).isEqualTo(4.9);
        assertThat(elite.get(1).getRating()).isEqualTo(4.8);
    }

    @Test
    void testFindSummariesByCity_ProyeccionDTO() {
        List<CourierSummary> summaries = courierRepository.findSummariesByCity("Madrid");

        assertThat(summaries).hasSize(2);
        assertThat(summaries).extracting(CourierSummary::name)
                .containsExactlyInAnyOrder("Carlos Ruiz", "Marta Gómez");
    }

    @Test
    void testPaginacion_RetornaPaginaConTamañoCorrecto() {
        PageRequest pageable = PageRequest.of(0, 1, Sort.by("rating").descending());
        Page<Courier> page = courierRepository.findByCity("Madrid", pageable);

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent().get(0).getName()).isEqualTo("Carlos Ruiz");
    }
}