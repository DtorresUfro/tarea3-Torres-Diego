package com.isof.controller;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PrestamoControllerTest {
    @LocalServerPort
    private int puerto;

    @Test
    void aceptaPrestamoValido() throws Exception {
        JsonNode respuesta = enviar("INF-0042,20.345.678-6,estudiante,2020-11-10,2020-11-17", 200);
        assertTrue(respuesta.get("valido").asBoolean());
        assertEquals("Préstamo validado correctamente", respuesta.get("mensaje").asString());
        assertFalse(respuesta.has("errores"));}

    @Test
    void devuelveErroresEnOrden() throws Exception {
        JsonNode respuesta = enviar("INF-0042,20.345.678-5,estudiante,2020-11-10,2020-11-18", 200);
        assertFalse(respuesta.get("valido").asBoolean());
        JsonNode errores = respuesta.get("errores");
        assertEquals(2, errores.size());
        assertEquals("rut_usuario", errores.get(0).get("campo").asString());
        assertEquals("fecha_devolucion", errores.get(1).get("campo").asString());}

    @Test
    void rechazaCadenaIncompleta() throws Exception {
        JsonNode respuesta = enviar("INF-0042,20.345.678-6", 400);
        assertFalse(respuesta.get("valido").asBoolean());
        JsonNode errores = respuesta.get("errores");
        assertEquals(1, errores.size());
        assertEquals("cadena", errores.get(0).get("campo").asString());
        assertEquals("La cadena debe contener exactamente 5 campos", errores.get(0).get("mensaje").asString());}

    private JsonNode enviar(String cadena, int estado) throws Exception {
        URI url = URI.create("http://localhost:" + puerto + "/api/prestamos/validar");
        HttpRequest solicitud = HttpRequest.newBuilder(url)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"cadena\":\"" + cadena + "\"}"))
                .build();
        try (HttpClient cliente = HttpClient.newHttpClient()) {
            HttpResponse<String> respuesta = cliente.send(solicitud, HttpResponse.BodyHandlers.ofString());
            assertEquals(estado, respuesta.statusCode());
            JsonNode json = new ObjectMapper().readTree(respuesta.body());
            Instant.parse(json.get("timestamp").asString());
            return json;}}
}
