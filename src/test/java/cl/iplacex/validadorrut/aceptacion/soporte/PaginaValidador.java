package cl.iplacex.validadorrut.aceptacion.soporte;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object de la página del validador. Si cambia el HTML, se ajusta solo aquí
 * y los escenarios no se tocan. Usa esperas explícitas (nada de Thread.sleep).
 */
public class PaginaValidador {

    private static final By CAMPO_RUT = By.id("rut");
    private static final By BOTON_VALIDAR = By.id("validar");
    private static final By RESULTADO = By.id("resultado");

    private final WebDriver driver;
    private final WebDriverWait espera;

    public PaginaValidador(WebDriver driver) {
        this.driver = driver;
        this.espera = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public PaginaValidador abrir() {
        driver.get(Ambiente.urlBase() + "/");
        espera.until(ExpectedConditions.visibilityOfElementLocated(CAMPO_RUT));
        return this;
    }

    public void validar(String rut) {
        driver.findElement(CAMPO_RUT).clear();
        driver.findElement(CAMPO_RUT).sendKeys(rut);
        driver.findElement(BOTON_VALIDAR).click();
    }

    /** Espera a que aparezca un resultado (el área parte vacía) y lo devuelve. */
    public String resultado() {
        espera.until(d -> !d.findElement(RESULTADO).getText().isBlank());
        return driver.findElement(RESULTADO).getText();
    }
}
