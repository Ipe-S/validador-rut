package cl.iplacex.validadorrut.validacion;

/**
 * Se lanza cuando el texto recibido ni siquiera tiene forma de RUT
 * (vacío, letras en el cuerpo, largo fuera de rango).
 * La API la traduce a HTTP 400.
 */
public class FormatoRutInvalidoException extends RuntimeException {

    public static final String MENSAJE = "Formato de RUT inválido";

    public FormatoRutInvalidoException() {
        super(MENSAJE);
    }
}
