package cl.iplacex.validadorrut.aceptacion.soporte;

/**
 * Dónde está el ambiente contra el que corren los acceptance tests.
 * Se pasa con -Dbase.url (en el deployment pipeline apunta a la ranura nueva, green).
 */
public final class Ambiente {

    private Ambiente() {
    }

    public static String urlBase() {
        String url = System.getProperty("base.url", "http://localhost:8080");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
