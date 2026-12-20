package com.isof.validator;

import com.isof.validator.PrestamoValidator.ErrorValidacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrestamoValidatorTest {

    private static final String SOLICITUD = "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17";
    private static final String FORMATO_FECHA = "Formato de fecha no válido";
    private static final ErrorValidacion TIPO_INVALIDO =
            new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido");
    private static final ErrorValidacion PLAZO_EXCEDIDO = new ErrorValidacion(
            "fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario");

    private final PrestamoValidator validator = new PrestamoValidator(
            Clock.fixed(Instant.parse("2026-11-10T12:00:00Z"), ZoneOffset.UTC));

    private void comprobar(String cadena, ErrorValidacion... esperados) {
        assertEquals(List.of(esperados), validator.validar(cadena));
    }

    // CP-01 a CP-03. El préstamo comienza hoy y termina en el límite permitido.
    @ParameterizedTest
    @CsvSource({"estudiante,2026-11-17", "funcionario,2026-11-20", "docente,2026-11-24"})
    void aceptaPlazoMaximo(String tipo, String devolucion) {
        comprobar("INF-0042,20.345.678-6," + tipo + ",2026-11-10," + devolucion);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "INF-0042,20.345.678-6,estudiante,2026-11-10", SOLICITUD + ",extra"})
    void cantidadIncorrectaProduceSoloErrorDeCadena(String cadena) {
        comprobar(cadena, new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"INF-0001", "MAT-0107", "FIS-0230", "QUI-0015", "HIS-0500"})
    void aceptaOtrosLibrosDelCatalogo(String codigo) {
        comprobar(SOLICITUD.replace("INF-0042", codigo));
    }

    // CP-04
    @ParameterizedTest
    @ValueSource(strings = {"inf-0042", "IN-0042", "INF0042", "INF-042", "INF-00A2"})
    void formatoIncorrectoTienePrioridadSobreCatalogo(String codigo) {
        comprobar(SOLICITUD.replace("INF-0042", codigo),
                new ErrorValidacion("codigo_libro", "Formato de código no válido"));
    }

    @Test
    void rechazaCodigoAusenteDelCatalogo() {
        comprobar(SOLICITUD.replace("INF-0042", "INF-9999"),
                new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
    }

    @Test
    void aceptaRutConKMayuscula() {
        comprobar(SOLICITUD.replace("20.345.678-6", "20.345.676-K"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"20345678-6", "20.345.676-k", "20.345.6786"})
    void rechazaFormatoDeRut(String rut) {
        comprobar(SOLICITUD.replace("20.345.678-6", rut),
                new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        comprobar(SOLICITUD.replace("678-6", "678-5"),
                new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
    }

    // CP-05
    @ParameterizedTest
    @ValueSource(strings = {"externo", "Estudiante", ""})
    void rechazaTipoNoPermitido(String tipo) {
        comprobar(SOLICITUD.replace("estudiante", tipo), TIPO_INVALIDO);
    }

    @Test
    void aceptaPrestamoPasadoDeUnDia() {
        comprobar("INF-0042,20.345.678-6,estudiante,2026-11-09,2026-11-10");
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-02-30", "10/11/2026", "2026-1-10"})
    void rechazaFechaDePrestamoInvalida(String fecha) {
        comprobar(SOLICITUD.replace("2026-11-10", fecha),
                new ErrorValidacion("fecha_prestamo", FORMATO_FECHA));
    }

    @Test
    void prestamoFuturoOmiteComparacionConDevolucion() {
        comprobar(SOLICITUD.replace("2026-11-10", "2026-11-18"),
                new ErrorValidacion("fecha_prestamo",
                        "La fecha de préstamo no puede ser posterior a la fecha actual"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-11-31", "17/11/2026", ""})
    void rechazaDevolucionInvalidaInclusoSiEstaVacia(String fecha) {
        comprobar(SOLICITUD.replace("2026-11-17", fecha),
                new ErrorValidacion("fecha_devolucion", FORMATO_FECHA));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-11-10", "2026-11-09"})
    void rechazaDevolucionIgualOAnteriorAlPrestamo(String fecha) {
        comprobar(SOLICITUD.replace("2026-11-17", fecha), new ErrorValidacion(
                "fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"));
    }

    // CP-06 y el mismo límite superado por un día para los demás tipos.
    @ParameterizedTest
    @CsvSource({"estudiante,2026-11-18", "funcionario,2026-11-21", "docente,2026-11-25"})
    void rechazaUnDiaSobreElMaximo(String tipo, String devolucion) {
        comprobar("INF-0042,20.345.678-6," + tipo + ",2026-11-10," + devolucion, PLAZO_EXCEDIDO);
    }

    @Test
    void tipoInvalidoOmiteComparacionDeFechas() {
        comprobar("INF-0042,20.345.678-6,externo,2026-11-10,2026-11-09", TIPO_INVALIDO);
    }

    @Test
    void informaUnErrorPorCampoEnOrdenInclusoConFechasInvalidas() {
        comprobar("inf-0042,20.345.678-5,externo,2026-02-30,2026-02-31",
                new ErrorValidacion("codigo_libro", "Formato de código no válido"),
                new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"),
                TIPO_INVALIDO,
                new ErrorValidacion("fecha_prestamo", FORMATO_FECHA),
                new ErrorValidacion("fecha_devolucion", FORMATO_FECHA));
    }
}
