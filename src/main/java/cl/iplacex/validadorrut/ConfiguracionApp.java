package cl.iplacex.validadorrut;

import cl.iplacex.validadorrut.validacion.ValidadorRut;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra las clases de dominio como beans. Las clases de {@code validacion} no conocen
 * Spring a propósito: así sus pruebas unitarias son simples "new" sin levantar contexto.
 */
@Configuration
public class ConfiguracionApp {

    @Bean
    public ValidadorRut validadorRut() {
        return new ValidadorRut();
    }
}
