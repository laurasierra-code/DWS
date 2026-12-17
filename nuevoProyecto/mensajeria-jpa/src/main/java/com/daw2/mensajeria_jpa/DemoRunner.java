
package com.daw2.mensajeria_jpa;

import com.daw2.mensajeria_jpa.dto.CourierDetailResponse;
import com.daw2.mensajeria_jpa.model.Address;
import com.daw2.mensajeria_jpa.model.Courier;
import com.daw2.mensajeria_jpa.model.CourierLicense;
import com.daw2.mensajeria_jpa.model.Delivery;
import com.daw2.mensajeria_jpa.model.DeliveryZone;
import com.daw2.mensajeria_jpa.model.VehicleType;
import com.daw2.mensajeria_jpa.repository.CourierRepository;
import com.daw2.mensajeria_jpa.service.CourierService;
import org.hibernate.LazyInitializationException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DemoRunner {

    @Bean
    CommandLineRunner runDemo(CourierService service, CourierRepository repository) {
        return args -> {
            System.out.println("=== 1. CREATE ===");
            Courier ana = new Courier("Ana López", "ana@express.com", VehicleType.BIKE, "Malaga", 10.00);
            Courier luis = new Courier("Luis Pérez", "luis@express.com", VehicleType.VAN, "Madrid", 5.00);
            Courier maria = new Courier("María García", "maria@express.com", VehicleType.VAN, "Barcelona", 7.00);

            System.out.println("=== 2. RELATION MAPPING ===");
            DeliveryZone centro = new DeliveryZone("MAD-CENTRO", "Madrid Centro");
            ana.addDelivery(new Delivery("TRK-ANA-001",
                    new Address("Calle Larios 1", "Malaga", "29001"),
                    new Address("Centro logístico", "Malaga", "29001")));
            ana.addDelivery(new Delivery("TRK-ANA-002",
                    new Address("Avenida Andalucia 10", "Malaga", "29001"),
                    new Address("Centro logístico", "Malaga", "29001")));
            ana.assignLicense(new CourierLicense("LIC-ANA-001", LocalDate.now().plusYears(2)));
            ana.addZone(centro);
            luis.addZone(centro);
            maria.addZone(centro);
            repository.saveAll(List.of(ana, luis, maria));
            System.out.println("Entregas de Ana: " + ana.getDeliveries().size());
            System.out.println("Licencia de Ana: " + ana.getLicense().getLicenseNumber());
            System.out.println("Zona compartida: " + centro.getCode());

            System.out.println("=== 3. READ ===");
            service.findAll().forEach(System.out::println);

            System.out.println("=== 4. LAZY INITIALIZATION ===");
            Courier detachedAna = service.findById(ana.getId());
            System.out.println("Mensajera cargada: " + detachedAna.getName());
            try {
                System.out.println("Entregas: " + detachedAna.getDeliveries().size());
            } catch (LazyInitializationException expected) {
                System.out.println("LazyInitializationException esperada: la sesión ya está cerrada.");
            }
            CourierDetailResponse details = service.getCourierDetails(ana.getId());
            System.out.println("Detalle convertido a DTO dentro de la transacción: " + details);

            System.out.println("=== 5. N+1 ===");
            service.getCourierDeliveryCountsNPlusOne().forEach(System.out::println);

            System.out.println("=== 6. N+1 OPTIMIZADO: JOIN FETCH ===");
            repository.findAllWithDeliveriesJoinFetch().forEach(courier -> System.out
                    .println(courier.getName() + ": " + courier.getDeliveries().size() + " deliveries"));

            System.out.println("=== 7. N+1 OPTIMIZADO: ENTITY GRAPH ===");
            repository.findAllWithDeliveriesEntityGraph().forEach(courier -> System.out
                    .println(courier.getName() + ": " + courier.getDeliveries().size() + " deliveries"));

            System.out.println("=== 8. UPDATE ===");
            service.updateVehicle(ana.getId(), VehicleType.MOTORCYCLE);
            System.out.println("Actualizado: " + service.findById(ana.getId()));

            System.out.println("=== 9. DELETE ===");
            service.delete(luis.getId());
            System.out.println("Restantes: " + service.findAll().size());

            //System.out.println("=== 10. PAGINACIÓN ===");
            //Courier c = service.findCourierWithoutDeliveries(1L);
            //System.out.println("Nombre: " + c.getName()); // Funciona: 'name' ya venía en el SELECT inicial

            // ¡AQUÍ SALTA LA EXCEPCIÓN! La sesión ya está cerrada y el proxy no puede ir a
            // MySQL:
            // System.out.println("Total envíos: " + c.getDeliveries().size());



            System.out.println("=== 11. DTOs para evitar LazyInitializationException ===");
            // Así también salta la excepción, porque no hay que manejar entidades fuera de
            // la transacción, sino DTOs que ya tengan los datos necesarios:
            // Courier c1 = service.findById(1L);
            // Delivery d1 = new Delivery("TRACK123", new Address("Calle Falsa 123",
            // "Madrid", "28080"));
            // c1.addDelivery(d1);
            /*
             * Aquí c1 está fuera de la transacción, y d1 es una entidad nueva que no está
             * en la sesión, así que al hacer c1.getDeliveries().size() salta la excepción:
             */
            // System.out.println("Total envíos: " + c1.getDeliveries().size());

            // Así no daría problemas, porque el servicio lo gestiona dentro de la
            // transacción y devuelve un DTO con los datos ya cargados:
            CourierDetailResponse c2 = service.addDelivery(1L, "TRACK456",
                    new Address("Calle Falsa 456", "Madrid", "28080"));

            System.out.println("Nombre: " + c2.name());
            System.out.println("Total envíos: " + c2.deliveries().size());

        };
    }
}
