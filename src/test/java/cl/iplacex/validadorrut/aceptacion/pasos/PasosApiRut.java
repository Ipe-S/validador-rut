package cl.iplacex.validadorrut.aceptacion.pasos;

import static org.assertj.core.api.Assertions.assertThat;

import cl.iplacex.validadorrut.aceptacion.soporte.ClienteApiRut;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.restassured.response.Response;

/**
 * Pasos de la API. Cucumber crea una instancia nueva por escenario, así que
 * la respuesta guardada nunca se mezcla entre escenarios (atomicidad).
 */
public class PasosApiRut {

    private final ClienteApiRut cliente = new ClienteApiRut();
    private Response respuesta;

    @Dado("que el servicio de validación está disponible")
    public void servicioDisponible() {
        Response salud = cliente.salud();
        assertThat(salud.statusCode())
                .as("El ambiente no está sano: %s", salud.asString())
                .isEqualTo(200);
    }

    @Cuando("valido el RUT {string}")
    public void validoElRut(String rut) {
        respuesta = cliente.validar(rut);
    }

    @Entonces("el RUT se informa como válido")
    public void rutValido() {
        assertThat(respuesta.statusCode()).isEqualTo(200);
        assertThat(respuesta.jsonPath().getBoolean("valido")).isTrue();
    }

    @Entonces("el RUT normalizado es {string}")
    public void rutNormalizado(String esperado) {
        assertThat(respuesta.jsonPath().getString("rut")).isEqualTo(esperado);
    }

    @Entonces("el resultado de validez es {string}")
    public void resultadoDeValidez(String siONo) {
        assertThat(respuesta.statusCode()).isEqualTo(200);
        assertThat(respuesta.jsonPath().getBoolean("valido")).isEqualTo(siONo.equals("sí"));
    }

    @Entonces("el mensaje es {string}")
    public void mensaje(String esperado) {
        assertThat(respuesta.jsonPath().getString("mensaje")).isEqualTo(esperado);
    }

    @Entonces("la respuesta es un error de formato con el mensaje {string}")
    public void errorDeFormato(String esperado) {
        assertThat(respuesta.statusCode()).isEqualTo(400);
        assertThat(respuesta.jsonPath().getString("mensaje")).isEqualTo(esperado);
    }
}
