package cl.iplacex.validadorrut.api;

import cl.iplacex.validadorrut.simulacion.SimuladorFalla;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de salud que usa el deployment pipeline (smoke test, verificación posterior
 * al switch y rollback). Informa versión y color para saber qué está atendiendo el tráfico.
 */
@RestController
public class SaludController {

    private final String version;
    private final String color;
    private final SimuladorFalla simulador;

    public SaludController(@Value("${app.version}") String version,
                           @Value("${app.color}") String color,
                           SimuladorFalla simulador) {
        this.version = version;
        this.color = color;
        this.simulador = simulador;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> salud() {
        if (simulador.saludDegradada()) {
            // Solo en la demo de rollback (SIMULAR_FALLA=degradacion).
            return respuesta(HttpStatus.SERVICE_UNAVAILABLE, "DOWN");
        }
        return respuesta(HttpStatus.OK, "UP");
    }

    private ResponseEntity<Map<String, String>> respuesta(HttpStatus http, String estado) {
        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("status", estado);
        cuerpo.put("version", version);
        cuerpo.put("color", color);
        return ResponseEntity.status(http).body(cuerpo);
    }
}
