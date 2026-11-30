package cl.iplacex.validadorrut.simulacion;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

/**
 * Simula fallas para DEMOSTRAR el deployment pipeline, sin meter código roto al repositorio.
 *
 * <ul>
 *   <li>{@code ninguna}: comportamiento normal (valor por defecto).</li>
 *   <li>{@code aceptacion}: los RUT válidos se informan como inválidos. Los acceptance tests
 *       lo detectan antes del switch, así que el tráfico nunca llega a esta versión.</li>
 *   <li>{@code degradacion}: la app parte sana y, pasados N segundos, /api/health responde 503.
 *       Simula algo que solo aparece después de un rato en producción (fuga de conexiones,
 *       caché que se llena). Pasa los tests, recibe tráfico y el monitoreo gatilla el rollback.</li>
 * </ul>
 *
 * <p>Recibe un {@link Clock} para que las pruebas unitarias puedan "adelantar el tiempo".</p>
 */
public class SimuladorFalla {

    public enum Modo { NINGUNA, ACEPTACION, DEGRADACION }

    private final Modo modo;
    private final Duration degradarTras;
    private final Clock reloj;
    private final Instant inicio;

    public SimuladorFalla(String modo, long segundosHastaDegradar, Clock reloj) {
        this.modo = interpretar(modo);
        this.degradarTras = Duration.ofSeconds(segundosHastaDegradar);
        this.reloj = reloj;
        this.inicio = reloj.instant();
    }

    public Modo modo() {
        return modo;
    }

    /** true si la app debe "equivocarse" en la validación (modo aceptacion). */
    public boolean alterarValidacion() {
        return modo == Modo.ACEPTACION;
    }

    /** true si /api/health debe responder 503 (modo degradacion y ya pasó el plazo). */
    public boolean saludDegradada() {
        if (modo != Modo.DEGRADACION) {
            return false;
        }
        Duration transcurrido = Duration.between(inicio, reloj.instant());
        return transcurrido.compareTo(degradarTras) >= 0;
    }

    private static Modo interpretar(String valor) {
        if (valor == null || valor.isBlank()) {
            return Modo.NINGUNA;
        }
        try {
            return Modo.valueOf(valor.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            // Mejor caerse al arrancar que desplegar con una configuración que nadie entiende.
            throw new IllegalArgumentException(
                    "SIMULAR_FALLA inválido: '" + valor + "'. Use ninguna, aceptacion o degradacion", e);
        }
    }
}
