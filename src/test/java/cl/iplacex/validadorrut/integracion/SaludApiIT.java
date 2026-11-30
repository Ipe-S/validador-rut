package cl.iplacex.validadorrut.integracion;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Prueba de integración del endpoint de salud que usa el deployment pipeline.
 * Se fija el color "blue" para comprobar que la configuración por variable llega a la respuesta.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"app.color=blue", "app.simular-falla=ninguna"})
@DisplayName("API /api/health (integración)")
class SaludApiIT {

    @LocalServerPort
    private int puerto;

    @BeforeEach
    void configurarRestAssured() {
        RestAssured.port = puerto;
    }

    @Test
    @DisplayName("Salud responde 200 UP con versión y color")
    void saludUp() {
        given()
                .when().get("/api/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("color", equalTo("blue"))
                .body("version", not(emptyOrNullString()));
    }
}
