package cl.iplacex.validadorrut.aceptacion.pasos;

import static org.assertj.core.api.Assertions.assertThat;

import cl.iplacex.validadorrut.aceptacion.soporte.PaginaValidador;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Pasos de la interfaz web con Selenium. El navegador se abre solo para escenarios
 * @ui y se cierra siempre al final, pase o falle (ambiente limpio por escenario).
 */
public class PasosPaginaWeb {

    private WebDriver driver;
    private PaginaValidador pagina;

    @Before("@ui")
    public void abrirNavegador() {
        ChromeOptions opciones = new ChromeOptions();
        // headless: en el pipeline no hay pantalla
        opciones.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,800");
        driver = new ChromeDriver(opciones);
        pagina = new PaginaValidador(driver);
    }

    @After("@ui")
    public void cerrarNavegador(Scenario escenario) {
        if (driver == null) {
            return;
        }
        // Captura adjunta al reporte de Cucumber: si falla, se ve qué tenía la página
        byte[] captura = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        escenario.attach(captura, "image/png", "pagina-al-terminar");
        driver.quit();
    }

    @Dado("que abro la página del validador")
    public void abroLaPagina() {
        pagina.abrir();
    }

    @Cuando("ingreso el RUT {string} y presiono Validar")
    public void ingresoYValido(String rut) {
        pagina.validar(rut);
    }

    @Entonces("la página muestra {string}")
    public void paginaMuestra(String esperado) {
        assertThat(pagina.resultado()).isEqualTo(esperado);
    }
}
