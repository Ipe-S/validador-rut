package cl.iplacex.validadorrut.validacion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas unitarias del dígito verificador.
 * Cada prueba crea su propio validador y revisa una sola cosa: no comparten estado
 * ni dependen del orden en que se ejecuten.
 */
@DisplayName("Validador de RUT: dígito verificador")
class ValidadorRutTest {

    private final ValidadorRut validador = new ValidadorRut();

    @Test
    @DisplayName("RUT válido con puntos y guion")
    void rutValidoConPuntosYGuion() {
        ResultadoValidacion resultado = validador.validar("12.345.678-5");

        assertThat(resultado.valido()).isTrue();
        assertThat(resultado.rut()).isEqualTo("12345678-5");
        assertThat(resultado.mensaje()).isEqualTo("RUT válido");
    }

    @Test
    @DisplayName("RUT válido sin puntos ni guion")
    void rutValidoSinPuntosNiGuion() {
        ResultadoValidacion resultado = validador.validar("123456785");

        assertThat(resultado.valido()).isTrue();
        assertThat(resultado.rut()).isEqualTo("12345678-5");
    }

    @Test
    @DisplayName("RUT válido con k minúscula se normaliza a K")
    void rutValidoConKMinuscula() {
        ResultadoValidacion resultado = validador.validar("10.000.013-k");

        assertThat(resultado.valido()).isTrue();
        assertThat(resultado.rut()).isEqualTo("10000013-K");
    }

    @Test
    @DisplayName("RUT de 7 dígitos con DV K")
    void rutDeSieteDigitos() {
        ResultadoValidacion resultado = validador.validar("1.000.005-K");

        assertThat(resultado.valido()).isTrue();
        assertThat(resultado.rut()).isEqualTo("1000005-K");
    }

    @Test
    @DisplayName("RUT cuyo dígito verificador es 0")
    void rutConDigitoVerificadorCero() {
        assertThat(validador.validar("10.000.004-0").valido()).isTrue();
    }

    @Test
    @DisplayName("Dígito verificador incorrecto")
    void digitoVerificadorIncorrecto() {
        ResultadoValidacion resultado = validador.validar("12.345.678-9");

        assertThat(resultado.valido()).isFalse();
        assertThat(resultado.rut()).isEqualTo("12345678-9");
        assertThat(resultado.mensaje()).isEqualTo("Dígito verificador incorrecto");
    }

    @Test
    @DisplayName("K en un RUT que no termina en K es incorrecto")
    void kDondeNoCorresponde() {
        assertThat(validador.validar("12.345.678-K").valido()).isFalse();
    }

    @ParameterizedTest(name = "cuerpo {0} tiene DV {1}")
    @DisplayName("Cálculo del dígito verificador (módulo 11)")
    @CsvSource({
            "12345678, 5",
            "10000013, K",
            "10000004, 0",
            "11111111, 1",
            "9999999, 3",
            "24000000, 8"
    })
    void calculaDigitoVerificador(String cuerpo, char esperado) {
        assertThat(validador.calcularDigitoVerificador(cuerpo)).isEqualTo(esperado);
    }
}
