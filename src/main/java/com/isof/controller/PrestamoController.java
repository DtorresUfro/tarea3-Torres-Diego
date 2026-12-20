package com.isof.controller;
import com.isof.validator.PrestamoValidator;
import com.isof.validator.PrestamoValidator.ErrorValidacion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
public class PrestamoController {
    private final PrestamoValidator validator = new PrestamoValidator(Clock.systemDefaultZone());

    public record Solicitud(String cadena) {}
    public record Exito(boolean valido, String mensaje, Instant timestamp) {}
    public record Fallo(boolean valido, List<ErrorValidacion> errores, Instant timestamp) {}

    @PostMapping("/api/prestamos/validar")
    public ResponseEntity<?> validar(@RequestBody Solicitud solicitud) {
        List<ErrorValidacion> errores = validator.validar(solicitud.cadena());
        Instant timestamp = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        if (errores.isEmpty()) {
            return ResponseEntity.ok(new Exito(true, "Préstamo validado correctamente", timestamp));}

        Fallo respuesta = new Fallo(false, errores, timestamp);
        if (errores.getFirst().campo().equals("cadena")) {
            return ResponseEntity.badRequest().body(respuesta);}
        return ResponseEntity.ok(respuesta);}
}
