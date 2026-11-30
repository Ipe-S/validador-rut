package cl.iplacex.validadorrut;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del validador de RUT.
 * La lógica de negocio vive en el paquete {@code validacion}; esta clase solo levanta Spring.
 */
@SpringBootApplication
public class ValidadorRutApplication {

    public static void main(String[] args) {
        SpringApplication.run(ValidadorRutApplication.class, args);
    }
}
