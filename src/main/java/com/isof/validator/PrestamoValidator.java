package com.isof.validator;

import org.springframework.core.io.ClassPathResource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PrestamoValidator {
    private final Clock reloj;
    private final List<String> catalogo;
    private static final Map<String, Integer> PLAZOS = Map.of(
            "estudiante", 7, "funcionario", 10, "docente", 14);

    public PrestamoValidator(Clock reloj) {
        this.reloj = reloj;
        this.catalogo = cargarCatalogo();
    }

    private List<String> cargarCatalogo() {
        try {
            String csv = new ClassPathResource("libros.csv").getContentAsString(StandardCharsets.UTF_8);
            return csv.lines().skip(1).map(fila -> fila.split(",", 2)[0]).toList();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer libros.csv", e);
        }
    }

    public record ErrorValidacion(String campo, String mensaje) {}

    public List<ErrorValidacion> validar(String cadena) {
        String[] campos = cadena == null ? new String[0] : cadena.split(",", -1);
        if (campos.length != 5) {
            return List.of(new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"));
        }

        List<ErrorValidacion> errores = new ArrayList<>();
        validarCodigo(campos[0], errores);
        validarRut(campos[1], errores);
        Integer plazo = validarTipo(campos[2], errores);
        LocalDate prestamo = validarPrestamo(campos[3], errores);
        validarDevolucion(campos[4], prestamo, plazo, errores);
        return errores;
    }

    private void validarCodigo(String codigo, List<ErrorValidacion> errores) {
        if (!codigo.matches("[A-Z]{3}-[0-9]{4}")) {
            errores.add(new ErrorValidacion("codigo_libro", "Formato de código no válido"));
        } else if (!catalogo.contains(codigo)) {
            errores.add(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }
    }

    private void validarRut(String rut, List<ErrorValidacion> errores) {
        if (!rut.matches("[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}-[0-9K]")) {
            errores.add(new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
        } else if (!digitoCorrecto(rut)) {
            errores.add(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }
    }

    private Integer validarTipo(String tipo, List<ErrorValidacion> errores) {
        Integer plazo = PLAZOS.get(tipo);
        if (plazo == null) {
            errores.add(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
        }
        return plazo;
    }

    private LocalDate validarPrestamo(String texto, List<ErrorValidacion> errores) {
        LocalDate prestamo = leerFecha(texto);
        if (prestamo == null) {
            errores.add(new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"));
        } else if (prestamo.isAfter(LocalDate.now(reloj))) {
            errores.add(new ErrorValidacion("fecha_prestamo",
                    "La fecha de préstamo no puede ser posterior a la fecha actual"));
            return null;
        }
        return prestamo;
    }

    private void validarDevolucion(String texto, LocalDate prestamo, Integer plazo,
                                   List<ErrorValidacion> errores) {
        LocalDate devolucion = leerFecha(texto);
        if (devolucion == null) {
            errores.add(new ErrorValidacion("fecha_devolucion", "Formato de fecha no válido"));
            return;
        }
        if (prestamo == null || plazo == null) {
            return;
        }

        if (!devolucion.isAfter(prestamo)) {
            errores.add(new ErrorValidacion("fecha_devolucion",
                    "La fecha de devolución debe ser posterior a la fecha de préstamo"));
        } else if (devolucion.isAfter(prestamo.plusDays(plazo))) {
            errores.add(new ErrorValidacion("fecha_devolucion",
                    "El plazo excede el máximo permitido para el tipo de usuario"));
        }
    }

    private boolean digitoCorrecto(String rut) {
        String numero = rut.substring(0, rut.indexOf('-')).replace(".", "");
        int suma = 0;
        int factor = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += (numero.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int digito = (11 - suma % 11) % 11;
        return rut.endsWith(digito == 10 ? "K" : String.valueOf(digito));
    }

    private LocalDate leerFecha(String texto) {
        if (texto.length() != 10) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
