package cl.iplacex.validadorrut.api;

import cl.iplacex.validadorrut.validacion.ResultadoValidacion;
import cl.iplacex.validadorrut.validacion.ValidadorRut;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API de validación de RUT.
 * El controlador solo traduce HTTP ↔ dominio; la lógica está en {@link ValidadorRut}.
 */
@RestController
@RequestMapping("/api/rut")
public class RutController {

    private final ValidadorRut validador;

    public RutController(ValidadorRut validador) {
        this.validador = validador;
    }

    /**
     * GET /api/rut/12.345.678-5 → 200 {"rut":"12345678-5","valido":true,"mensaje":"RUT válido"}.
     * Si el texto no tiene forma de RUT responde 400 (ver {@link ManejadorErrores}).
     */
    @GetMapping("/{rut}")
    public ResultadoValidacion validar(@PathVariable String rut) {
        return validador.validar(rut);
    }
}
