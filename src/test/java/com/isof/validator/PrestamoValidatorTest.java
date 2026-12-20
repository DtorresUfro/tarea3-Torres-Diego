package com.isof.validator;
import com.isof.validator.PrestamoValidator.ErrorValidacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrestamoValidatorTest {
    private static final String SOLICITUD = "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17";
    private static final String FORMATO_FECHA = "Formato de fecha no válido";
    private static final ErrorValidacion TIPO_INVALIDO =
            new ErrorValidacion("tipo_usuario",
                    "Tipo de usuario no válido");
    private static final ErrorValidacion PLAZO_EXCEDIDO =
            new ErrorValidacion("fecha_devolucion",
                    "El plazo excede el máximo permitido para el tipo de usuario");
    private final PrestamoValidator validator =
            new PrestamoValidator(Clock.fixed(Instant.parse("2026-11-10T12:00:00Z"), ZoneOffset.UTC));

    private void comprobar(String cadena, ErrorValidacion... esperados) {
        assertEquals(List.of(esperados), validator.validar(cadena));
    }

    // Casos de prueba iniciales
    // CP-01 a CP-03.
    @ParameterizedTest
    @CsvSource({"estudiante,2026-11-17", "funcionario,2026-11-20", "docente,2026-11-24"})
    void aceptaPlazoMaximo(String tipo, String devolucion) {
        comprobar("INF-0042,20.345.678-6," + tipo + ",2026-11-10," + devolucion);}
    // CP-04
    @Test
    void formatoIncorrectoTienePrioridadSobreCatalogo() {
        comprobar(SOLICITUD.replace("INF-0042", "inf-0042"),
                new ErrorValidacion("codigo_libro", "Formato de código no válido"));}
    // CP-05
    @Test
    void rechazaTipoNoPermitido() {
        comprobar(SOLICITUD.replace("estudiante", "externo"), TIPO_INVALIDO);}
    // CP-06
    @Test
    void rechazaPlazoDeOchoDiasParaEstudiante() {
        comprobar(SOLICITUD.replace("2026-11-17", "2026-11-18"), PLAZO_EXCEDIDO);}

    // Pruebas complementarias TDD-Rojo
    @Test
    void rechazaCodigoAusenteDelCatalogo() {
        comprobar(SOLICITUD.replace("INF-0042", "INF-9999"),
                new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));}
    @Test
    void rechazaFormatoDeRut() {
        comprobar(SOLICITUD.replace("20.345.678-6", "20345678-6"),
                new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));}
    @Test
    void aceptaRutConDigitoVerificadorK() {
        comprobar(SOLICITUD.replace("20.345.678-6", "20.345.676-K"));}
    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        comprobar(SOLICITUD.replace("678-6", "678-5"),
                new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));}
    @Test
    void rechazaFechaConMesDeUnDigito() {
        comprobar(SOLICITUD.replace("2026-11-10", "2026-1-10"),
                new ErrorValidacion("fecha_prestamo", FORMATO_FECHA));}
    @Test
    void rechazaFechaDePrestamoInvalida() {
        comprobar(SOLICITUD.replace("2026-11-10", "2026-02-30"),
                new ErrorValidacion("fecha_prestamo", FORMATO_FECHA));}
    @Test
    void prestamoFuturoOmiteComparacionConDevolucion() {
        comprobar(SOLICITUD.replace("2026-11-10", "2026-11-18"),
                new ErrorValidacion("fecha_prestamo",
                        "La fecha de préstamo no puede ser posterior a la fecha actual"));}
    @Test
    void rechazaDevolucionInexistente() {
        comprobar(SOLICITUD.replace("2026-11-17", "2026-11-31"),
                new ErrorValidacion("fecha_devolucion", FORMATO_FECHA));}
    @Test
    void rechazaDevolucionAnteriorAlPrestamo() {
        comprobar(SOLICITUD.replace("2026-11-17", "2026-11-09"), new ErrorValidacion(
                "fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"));}
    @Test
    void rechazaCadenaNula() {
        comprobar(null, new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"));}
    @Test
    void rechazaCadenaDeCuatroCampos() {
        comprobar("INF-0042,20.345.678-6,estudiante,2026-11-10",
                new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"));}
    @Test
    void informaUnErrorPorCampoEnOrdenInclusoConFechasInvalidas() {
        comprobar("inf-0042,20.345.678-5,externo,2026-02-30,2026-02-31",
                new ErrorValidacion("codigo_libro", "Formato de código no válido"),
                new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"),
                TIPO_INVALIDO,
                new ErrorValidacion("fecha_prestamo", FORMATO_FECHA),
                new ErrorValidacion("fecha_devolucion", FORMATO_FECHA));}
}
