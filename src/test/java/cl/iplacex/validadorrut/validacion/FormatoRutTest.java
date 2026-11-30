package cl.iplacex.validadorrut.validacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas unitarias de casos borde de formato: lo que ni siquiera tiene forma de RUT
 * debe rechazarse con {@link FormatoRutInvalidoException} (la API lo traduce a HTTP 400).
 */
@DisplayName("Validador de RUT: formato")
class FormatoRutTest {

    private final ValidadorRut validador = new ValidadorRut();

    @ParameterizedTest(name = "[{index}] entrada vacía o nula: \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Entrada vacía es formato inválido")
    void entradaVacia(String entrada) {
        assertThatThrownBy(() -> validador.validar(entrada))
                .isInstanceOf(FormatoRutInvalidoException.class)
                .hasMessage("Formato de RUT inválido");
    }

    @ParameterizedTest(name = "[{index}] texto que no es RUT: \"{0}\"")
    @ValueSource(strings = {"hola-mundo", "12.3A5.678-5", "abcdefgh-k", "12345678-X"})
    @DisplayName("Letras en el cuerpo o DV distinto de 0-9/K es formato inválido")
    void letrasEnElRut(String entrada) {
        assertThatThrownBy(() -> validador.validar(entrada))
                .isInstanceOf(FormatoRutInvalidoException.class);
    }

    @ParameterizedTest(name = "[{index}] largo fuera de rango: \"{0}\"")
    @ValueSource(strings = {"123.456-7", "1-9", "123.456.789-0"})
    @DisplayName("Cuerpo con menos de 7 o más de 8 dígitos es formato inválido")
    void largoFueraDeRango(String entrada) {
        assertThatThrownBy(() -> validador.validar(entrada))
                .isInstanceOf(FormatoRutInvalidoException.class);
    }

    @Test
    @DisplayName("Espacios al inicio y al final se ignoran")
    void espaciosEnLosExtremos() {
        ResultadoValidacion resultado = validador.validar("  12.345.678-5 ");

        assertThat(resultado.valido()).isTrue();
        assertThat(resultado.rut()).isEqualTo("12345678-5");
    }

    @ParameterizedTest(name = "[{index}] espacios en medio: \"{0}\"")
    @ValueSource(strings = {"12 345 678-5", "12.345.678 - 5", "12345678 5", "10 000 013 k"})
    @DisplayName("Hotfix 1.0.1: espacios en medio del RUT se ignoran (copiado desde PDF)")
    void espaciosEnMedio(String entrada) {
        assertThat(validador.validar(entrada).valido()).isTrue();
    }
}
