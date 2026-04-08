package com.desafio.util;

public final class RutValidator {

    private RutValidator() {
    }

    /**
     * Valida un RUT chileno. Acepta formatos: 12345678-9, 12.345.678-9
     */
    public static boolean esValido(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            return false;
        }

        String rutLimpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();

        if (rutLimpio.length() < 2) {
            return false;
        }

        String cuerpo = rutLimpio.substring(0, rutLimpio.length() - 1);
        char dvIngresado = rutLimpio.charAt(rutLimpio.length() - 1);

        if (!cuerpo.matches("\\d+")) {
            return false;
        }

        char dvCalculado = calcularDigitoVerificador(cuerpo);
        return dvIngresado == dvCalculado;
    }

    /**
     * Calcula el dígito verificador de un RUT usando módulo 11.
     */
    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);

        if (resto == 11) return '0';
        if (resto == 10) return 'K';
        return Character.forDigit(resto, 10);
    }

    /**
     * Normaliza un RUT removiendo puntos y dejando formato 12345678-K.
     */
    public static String normalizar(String rut) {
        if (rut == null) return null;
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (limpio.length() < 2) return limpio;
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        return cuerpo + "-" + dv;
    }
}
