package cl.iplacex.validadorrut.api;

import cl.iplacex.validadorrut.validacion.FormatoRutInvalidoException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduce errores del dominio a respuestas HTTP con mensaje en español. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(FormatoRutInvalidoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> formatoInvalido(FormatoRutInvalidoException e) {
        return Map.of("mensaje", e.getMessage());
    }
}
