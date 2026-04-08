package com.desafio.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RutValidator")
class RutValidatorTest {

    // ==================== esValido ====================

    @ParameterizedTest
    @ValueSource(strings = {
            "12345678-5",
            "12.345.678-5",
            "11111111-1",
            "40000000-k",
            "40000000-K"
    })
    @DisplayName("debe aceptar RUTs con dígito verificador correcto")
    void esValido_rutsCorrecto_retornaTrue(String rut) {
        assertTrue(RutValidator.esValido(rut));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "12345678-0",
            "12345678-K",
            "11111111-2",
            "99999999-0"
    })
    @DisplayName("debe rechazar RUTs con dígito verificador incorrecto")
    void esValido_digitoIncorrecto_retornaFalse(String rut) {
        assertFalse(RutValidator.esValido(rut));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "abc", "1", "abcdefgh-i"})
    @DisplayName("debe rechazar RUTs con formato inválido")
    void esValido_formatoInvalido_retornaFalse(String rut) {
        assertFalse(RutValidator.esValido(rut));
    }

    // ==================== normalizar ====================

    @Test
    @DisplayName("debe normalizar removiendo puntos y manteniendo guion")
    void normalizar_conPuntos_removePuntos() {
        assertEquals("12345678-5", RutValidator.normalizar("12.345.678-5"));
    }

    @Test
    @DisplayName("debe normalizar convirtiendo a mayúsculas")
    void normalizar_conMinusculas_convierteAMayusculas() {
        assertEquals("40000000-K", RutValidator.normalizar("40000000-k"));
    }

    @Test
    @DisplayName("debe retornar null cuando el input es null")
    void normalizar_null_retornaNull() {
        assertNull(RutValidator.normalizar(null));
    }

    @Test
    @DisplayName("debe mantener formato si ya está normalizado")
    void normalizar_yaFormateado_sinCambios() {
        assertEquals("12345678-5", RutValidator.normalizar("12345678-5"));
    }
}
