package cl.iplacex.validadorrut.aceptacion;

import static io.cucumber.junit.platform.engine.Constants.FILTER_TAGS_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Punto de entrada de los ACCEPTANCE TESTS (escenarios BDD @acceptance).
 *
 * <p>No termina en Test ni en IT a propósito: así no corre en el build normal.
 * Solo se ejecuta con el perfil Maven "acceptance", contra un ambiente levantado:</p>
 * <pre>./mvnw -Pacceptance verify -Dbase.url=http://localhost:8080</pre>
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "cl.iplacex.validadorrut.aceptacion.pasos")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "@acceptance")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, html:target/cucumber-report.html, json:target/cucumber-report.json")
public class AceptacionSuite {
}
