
package com.daw2.mensajeria_jpa;

import com.daw2.mensajeria_jpa.model.Courier;
import com.daw2.mensajeria_jpa.model.VehicleType;
import com.daw2.mensajeria_jpa.service.CourierService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoRunner {

    @Bean
    CommandLineRunner runDemo(CourierService service) {
        return args -> {
            System.out.println("=== 1. CREATE ===");
            Courier ana = service.create("Ana López", "ana@express.com", VehicleType.BIKE , "Malaga", 10.00);
            Courier luis = service.create("Luis Pérez", "luis@express.com", VehicleType.VAN, "Madrid", 5.00);

            System.out.println("=== 2. READ ===");
            service.findAll().forEach(System.out::println);

            System.out.println("=== 3. UPDATE ===");
            service.updateVehicle(ana.getId(), VehicleType.MOTORCYCLE);
            System.out.println("Actualizado: " + service.findById(ana.getId()));

            System.out.println("=== 4. DELETE ===");
            service.delete(luis.getId());
            System.out.println("Restantes: " + service.findAll().size());
        };
    }
}

