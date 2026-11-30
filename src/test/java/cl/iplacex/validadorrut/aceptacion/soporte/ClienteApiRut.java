package cl.iplacex.validadorrut.aceptacion.soporte;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;

/**
 * Helper que sabe cómo hablar con la API. Los step definitions solo describen
 * el comportamiento y delegan aquí los detalles HTTP (buena práctica BDD: la lógica
 * no vive en los pasos).
 */
public class ClienteApiRut {

    private final String urlBase = Ambiente.urlBase();

    public Response salud() {
        return given().baseUri(urlBase).when().get("/api/health");
    }

    public Response validar(String rut) {
        // urlEncodingEnabled(true) por defecto: los puntos y la "k" viajan tal cual
        return given().baseUri(urlBase).pathParam("rut", rut).when().get("/api/rut/{rut}");
    }
}
