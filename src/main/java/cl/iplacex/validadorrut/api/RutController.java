package cl.iplacex.validadorrut.api;

import cl.iplacex.validadorrut.simulacion.SimuladorFalla;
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
    private final SimuladorFalla simulador;

    public RutController(ValidadorRut validador, SimuladorFalla simulador) {
        this.validador = validador;
        this.simulador = simulador;
    }

    /**
     * GET /api/rut/12.345.678-5 → 200 {"rut":"12345678-5","valido":true,"mensaje":"RUT válido"}.
     * Si el texto no tiene forma de RUT responde 400 (ver {@link ManejadorErrores}).
     */
    @GetMapping("/{rut}")
    public ResultadoValidacion validar(@PathVariable String rut) {
        ResultadoValidacion resultado = validador.validar(rut);
        if (simulador.alterarValidacion() && resultado.valido()) {
            // Solo en la demo del gate de aceptación (SIMULAR_FALLA=aceptacion).
            return new ResultadoValidacion(resultado.rut(), false, ResultadoValidacion.MENSAJE_DV_INCORRECTO);
        }
        return resultado;
    }
}
