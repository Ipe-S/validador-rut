package cl.iplacex.validadorrut;

import cl.iplacex.validadorrut.simulacion.SimuladorFalla;
import cl.iplacex.validadorrut.validacion.ValidadorRut;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra las clases de dominio como beans. Las clases de {@code validacion} y
 * {@code simulacion} no conocen Spring a propósito: así sus pruebas unitarias son simples
 * "new" sin levantar contexto.
 */
@Configuration
public class ConfiguracionApp {

    @Bean
    public ValidadorRut validadorRut() {
        return new ValidadorRut();
    }

    @Bean
    public SimuladorFalla simuladorFalla(@Value("${app.simular-falla}") String modo,
                                         @Value("${app.simular-falla-tras-segundos}") long segundos) {
        return new SimuladorFalla(modo, segundos, Clock.systemUTC());
    }
}
