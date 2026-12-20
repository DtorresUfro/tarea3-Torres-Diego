package com.isof.validator;

import java.time.Clock;
import java.util.List;

public class PrestamoValidator {
    private final Clock reloj;

    public PrestamoValidator(Clock reloj) {
        this.reloj = reloj;
    }
    public record ErrorValidacion(String campo, String mensaje) {}
    public List<ErrorValidacion> validar(String cadena) {
        throw new UnsupportedOperationException("Validación de préstamos pendiente");
    }
}
