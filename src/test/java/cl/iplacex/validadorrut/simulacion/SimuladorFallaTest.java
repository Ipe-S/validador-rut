package cl.iplacex.validadorrut.simulacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas unitarias de la falla simulada. Se usa un reloj controlado para "adelantar el tiempo"
 * sin esperar de verdad: la prueba sigue siendo rápida y determinista.
 */
@DisplayName("Simulador de falla")
class SimuladorFallaTest {

    /** Reloj de prueba al que se le puede sumar tiempo. */
    private static final class RelojManual extends Clock {
        private Instant ahora = Instant.parse("2026-12-01T12:00:00Z");

        void avanzar(Duration d) {
            ahora = ahora.plus(d);
        }

        @Override public Instant instant() { return ahora; }
        @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zona) { return this; }
    }

    @ParameterizedTest(name = "[{index}] valor \"{0}\" equivale a ninguna")
    @NullAndEmptySource
    @ValueSource(strings = {"ninguna", "NINGUNA", " ninguna "})
    @DisplayName("Sin falla: no altera nada")
    void sinFalla(String valor) {
        RelojManual reloj = new RelojManual();
        SimuladorFalla simulador = new SimuladorFalla(valor, 90, reloj);
        reloj.avanzar(Duration.ofHours(1));

        assertThat(simulador.modo()).isEqualTo(SimuladorFalla.Modo.NINGUNA);
        assertThat(simulador.alterarValidacion()).isFalse();
        assertThat(simulador.saludDegradada()).isFalse();
    }

    @Test
    @DisplayName("Modo aceptacion: altera la validación pero la salud sigue UP")
    void modoAceptacion() {
        RelojManual reloj = new RelojManual();
        SimuladorFalla simulador = new SimuladorFalla("aceptacion", 90, reloj);
        reloj.avanzar(Duration.ofHours(1));

        assertThat(simulador.alterarValidacion()).isTrue();
        assertThat(simulador.saludDegradada()).isFalse();
    }

    @Test
    @DisplayName("Modo degradacion: sano antes del plazo")
    void degradacionAntesDelPlazo() {
        RelojManual reloj = new RelojManual();
        SimuladorFalla simulador = new SimuladorFalla("degradacion", 90, reloj);
        reloj.avanzar(Duration.ofSeconds(89));

        assertThat(simulador.saludDegradada()).isFalse();
        assertThat(simulador.alterarValidacion()).isFalse();
    }

    @Test
    @DisplayName("Modo degradacion: cae al cumplirse el plazo")
    void degradacionTrasElPlazo() {
        RelojManual reloj = new RelojManual();
        SimuladorFalla simulador = new SimuladorFalla("degradacion", 90, reloj);
        reloj.avanzar(Duration.ofSeconds(90));

        assertThat(simulador.saludDegradada()).isTrue();
    }

    @Test
    @DisplayName("Valor desconocido: falla al arrancar con mensaje claro")
    void valorDesconocido() {
        assertThatThrownBy(() -> new SimuladorFalla("caos", 90, new RelojManual()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SIMULAR_FALLA inválido");
    }
}
