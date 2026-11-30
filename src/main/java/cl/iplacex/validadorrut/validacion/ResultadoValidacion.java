package cl.iplacex.validadorrut.validacion;

/**
 * Resultado de validar un RUT que sí tiene forma de RUT.
 *
 * @param rut     RUT normalizado, sin puntos y con guion (ej. "12345678-5")
 * @param valido  true si el dígito verificador corresponde
 * @param mensaje texto para mostrar al usuario
 */
public record ResultadoValidacion(String rut, boolean valido, String mensaje) {

    public static final String MENSAJE_VALIDO = "RUT válido";
    public static final String MENSAJE_DV_INCORRECTO = "Dígito verificador incorrecto";
}
