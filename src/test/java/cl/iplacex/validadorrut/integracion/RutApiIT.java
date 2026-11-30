package cl.iplacex.validadorrut.integracion;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Pruebas de INTEGRACIÓN: levantan la aplicación completa en un puerto aleatorio y la llaman
 * por HTTP real con REST Assured. Prueban que controlador, validador y manejo de errores
 * funcionan juntos. Las ejecuta Failsafe en la fase "verify" (sufijo IT).
 */
// La falla simulada se fija en "ninguna": ninguna variable del ambiente debe alterar estas pruebas
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.simular-falla=ninguna")
@DisplayName("API /api/rut (integración)")
class RutApiIT {

    @LocalServerPort
    private int puerto;

    @BeforeEach
    void configurarRestAssured() {
        RestAssured.port = puerto;
    }

    @Test
    @DisplayName("RUT válido responde 200 con valido=true")
    void rutValido() {
        given()
                .when().get("/api/rut/12.345.678-5")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("rut", equalTo("12345678-5"))
                .body("valido", equalTo(true))
                .body("mensaje", equalTo("RUT válido"));
    }

    @Test
    @DisplayName("RUT con k minúscula responde 200 normalizado a K")
    void rutConKMinuscula() {
        given()
                .when().get("/api/rut/10.000.013-k")
                .then()
                .statusCode(200)
                .body("rut", equalTo("10000013-K"))
                .body("valido", equalTo(true));
    }

    @Test
    @DisplayName("Dígito verificador incorrecto responde 200 con valido=false")
    void digitoIncorrecto() {
        given()
                .when().get("/api/rut/12.345.678-9")
                .then()
                .statusCode(200)
                .body("valido", equalTo(false))
                .body("mensaje", equalTo("Dígito verificador incorrecto"));
    }

    @Test
    @DisplayName("Texto que no es RUT responde 400 con mensaje en español")
    void formatoInvalido() {
        given()
                .when().get("/api/rut/hola-mundo")
                .then()
                .statusCode(400)
                .body("mensaje", equalTo("Formato de RUT inválido"));
    }
}
