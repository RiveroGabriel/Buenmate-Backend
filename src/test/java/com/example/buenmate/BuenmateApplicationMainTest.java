package com.example.buenmate;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class BuenmateApplicationMainTest {

    @Test
    void main_arrancaSpringConLaClaseDeLaAplicacion() {
        String[] args = {"--server.port=0"};
        // mockStatic evita levantar la aplicación de verdad: sólo verificamos que main() la lanza.
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            BuenmateApplication.main(args);

            spring.verify(() -> SpringApplication.run(BuenmateApplication.class, args));
        }
    }
}
