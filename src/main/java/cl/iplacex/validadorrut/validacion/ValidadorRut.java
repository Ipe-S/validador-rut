package cl.iplacex.validadorrut.validacion;

import java.util.regex.Pattern;

/**
 * Valida RUT chilenos con el algoritmo de módulo 11.
 *
 * <p>Acepta el RUT con o sin puntos, con o sin guion, y con la "k" en mayúscula o minúscula.
 * Primero normaliza, después revisa el formato y recién ahí calcula el dígito verificador.
 * Es una clase sin estado y sin dependencias de Spring, para poder probarla con pruebas
 * unitarias puras (rápidas y sin levantar nada).</p>
 */
public class ValidadorRut {

    /** Cuerpo de 7 u 8 dígitos (1.000.000 a 99.999.999) más el dígito verificador. */
    private static final Pattern FORMATO = Pattern.compile("^(\\d{7,8})([0-9K])$");

    public ResultadoValidacion validar(String entrada) {
        String limpio = normalizar(entrada);

        var coincidencia = FORMATO.matcher(limpio);
        if (!coincidencia.matches()) {
            throw new FormatoRutInvalidoException();
        }

        String cuerpo = coincidencia.group(1);
        char dvRecibido = coincidencia.group(2).charAt(0);
        String rutNormalizado = cuerpo + "-" + dvRecibido;

        boolean valido = calcularDigitoVerificador(cuerpo) == dvRecibido;
        String mensaje = valido ? ResultadoValidacion.MENSAJE_VALIDO : ResultadoValidacion.MENSAJE_DV_INCORRECTO;
        return new ResultadoValidacion(rutNormalizado, valido, mensaje);
    }

    /**
     * Calcula el dígito verificador: se multiplican los dígitos del cuerpo, de derecha
     * a izquierda, por la serie 2,3,4,5,6,7 (y se repite). Al resultado se le aplica 11 - (suma % 11).
     * 11 equivale a "0" y 10 a "K".
     */
    char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    /**
     * Quita todos los espacios (también los de en medio, típicos al copiar desde un PDF),
     * puntos y guion, y pasa la "k" a mayúscula.
     */
    private String normalizar(String entrada) {
        if (entrada == null) {
            return "";
        }
        return entrada.replaceAll("\\s+", "")
                .replace(".", "")
                .replace("-", "")
                .toUpperCase();
    }
}
