package com.desafio.servlet;

import com.desafio.model.Empleado;
import com.desafio.repository.EmpleadoRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("EmpleadoServlet - Integración")
class EmpleadoServletTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmpleadoRepository repository;

    private String empleadoJson(String nombre, String apellido, String rut,
                                 String cargo, int salario, int bono, int descuentos) {
        return String.format(
                "{\"nombre\":\"%s\",\"apellido\":\"%s\",\"rut\":\"%s\"," +
                "\"cargo\":\"%s\",\"salarioBase\":%d,\"bono\":%d,\"descuentos\":%d}",
                nombre, apellido, rut, cargo, salario, bono, descuentos);
    }

    private HttpEntity<String> jsonEntity(String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(json, headers);
    }

    private void insertarEmpleado(String nombre, String rut) {
        Empleado emp = new Empleado(nombre, "Test", rut, "Dev",
                new BigDecimal(800000), BigDecimal.ZERO, BigDecimal.ZERO);
        repository.save(emp);
    }

    // ==================== GET ====================

    @Test
    @DisplayName("GET debe retornar 200 y lista vacía cuando no hay empleados")
    void get_sinEmpleados_retorna200YListaVacia() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/empleados", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<?> lista = objectMapper.readValue(response.getBody(), List.class);
        assertTrue(lista.isEmpty());
    }

    @Test
    @DisplayName("GET debe retornar todos los empleados existentes")
    void get_conEmpleados_retornaTodos() throws Exception {
        insertarEmpleado("Juan", "12345678-5");
        insertarEmpleado("María", "11111111-1");

        ResponseEntity<String> response = restTemplate.getForEntity("/api/empleados", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<?> lista = objectMapper.readValue(response.getBody(), List.class);
        assertEquals(2, lista.size());
    }

    // ==================== POST - Casos exitosos ====================

    @Test
    @DisplayName("POST debe crear empleado y retornar 201 con datos completos")
    void post_empleadoValido_retorna201() throws Exception {
        String json = empleadoJson("Juan", "Pérez", "12345678-5", "Dev", 800000, 100000, 50000);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Empleado creado = objectMapper.readValue(response.getBody(), Empleado.class);
        assertNotNull(creado.getId());
        assertEquals("Juan", creado.getNombre());
        assertEquals("Pérez", creado.getApellido());
        assertEquals("12345678-5", creado.getRut());
    }

    @Test
    @DisplayName("POST debe asignar bono y descuentos a 0 si no se envían")
    void post_sinBonoNiDescuentos_asignaCero() throws Exception {
        String json = "{\"nombre\":\"Ana\",\"apellido\":\"López\",\"rut\":\"11111111-1\"," +
                       "\"cargo\":\"QA\",\"salarioBase\":500000}";

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Empleado creado = objectMapper.readValue(response.getBody(), Empleado.class);
        assertEquals(0, BigDecimal.ZERO.compareTo(creado.getBono()));
        assertEquals(0, BigDecimal.ZERO.compareTo(creado.getDescuentos()));
    }

    // ==================== POST - Validaciones campos requeridos ====================

    @Test
    @DisplayName("POST debe retornar 400 cuando faltan campos obligatorios")
    void post_camposVacios_retorna400() throws Exception {
        String json = "{\"nombre\":\"\",\"apellido\":\"\",\"rut\":\"\",\"cargo\":\"\"}";

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, List<String>> body = objectMapper.readValue(
                response.getBody(), new TypeReference<Map<String, List<String>>>() {});
        assertTrue(body.get("errores").size() >= 4);
    }

    @Test
    @DisplayName("POST debe retornar 400 con JSON inválido")
    void post_jsonInvalido_retorna400() throws Exception {
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity("esto no es json"), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // ==================== POST - Validación RUT ====================

    @Test
    @DisplayName("POST debe rechazar RUT con dígito verificador incorrecto")
    void post_rutInvalido_retorna400() throws Exception {
        String json = empleadoJson("Juan", "Pérez", "12345678-0", "Dev", 800000, 0, 0);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, List<String>> body = objectMapper.readValue(
                response.getBody(), new TypeReference<Map<String, List<String>>>() {});
        assertTrue(body.get("errores").stream().anyMatch(e -> e.contains("RUT")));
    }

    @Test
    @DisplayName("POST debe rechazar RUT duplicado")
    void post_rutDuplicado_retorna400() throws Exception {
        insertarEmpleado("Juan", "12345678-5");

        String json = empleadoJson("Pedro", "López", "12345678-5", "QA", 500000, 0, 0);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, List<String>> body = objectMapper.readValue(
                response.getBody(), new TypeReference<Map<String, List<String>>>() {});
        assertTrue(body.get("errores").stream()
                .anyMatch(e -> e.toLowerCase().contains("existe") || e.toLowerCase().contains("duplicado")));
    }

    // ==================== POST - Validación Salario ====================

    @Test
    @DisplayName("POST debe rechazar salario menor a $400,000")
    void post_salarioBajo_retorna400() throws Exception {
        String json = empleadoJson("Juan", "Pérez", "12345678-5", "Dev", 300000, 0, 0);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, List<String>> body = objectMapper.readValue(
                response.getBody(), new TypeReference<Map<String, List<String>>>() {});
        assertTrue(body.get("errores").stream()
                .anyMatch(e -> e.contains("400,000") || e.contains("400000")));
    }

    @Test
    @DisplayName("POST debe aceptar salario exactamente $400,000")
    void post_salarioMinimo_retorna201() throws Exception {
        String json = empleadoJson("Juan", "Pérez", "12345678-5", "Dev", 400000, 0, 0);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    // ==================== POST - Validación Bono ====================

    @Test
    @DisplayName("POST debe rechazar bono mayor al 50% del salario")
    void post_bonoExcesivo_retorna400() throws Exception {
        String json = empleadoJson("Juan", "Pérez", "12345678-5", "Dev", 500000, 300000, 0);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, List<String>> body = objectMapper.readValue(
                response.getBody(), new TypeReference<Map<String, List<String>>>() {});
        assertTrue(body.get("errores").stream().anyMatch(e -> e.toLowerCase().contains("bono")));
    }

    @Test
    @DisplayName("POST debe aceptar bono exactamente 50% del salario")
    void post_bonoExacto50_retorna201() throws Exception {
        String json = empleadoJson("Juan", "Pérez", "12345678-5", "Dev", 800000, 400000, 0);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    // ==================== POST - Validación Descuentos ====================

    @Test
    @DisplayName("POST debe rechazar descuentos mayores al salario base")
    void post_descuentosExcesivos_retorna400() throws Exception {
        String json = empleadoJson("Juan", "Pérez", "12345678-5", "Dev", 500000, 0, 600000);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, List<String>> body = objectMapper.readValue(
                response.getBody(), new TypeReference<Map<String, List<String>>>() {});
        assertTrue(body.get("errores").stream().anyMatch(e -> e.toLowerCase().contains("descuento")));
    }

    @Test
    @DisplayName("POST debe aceptar descuentos iguales al salario base")
    void post_descuentosIgualSalario_retorna201() throws Exception {
        String json = empleadoJson("Juan", "Pérez", "12345678-5", "Dev", 500000, 0, 500000);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    // ==================== POST - Múltiples errores ====================

    @Test
    @DisplayName("POST debe retornar múltiples errores de validación simultáneamente")
    void post_multiplesErrores_retornaTodos() throws Exception {
        String json = empleadoJson("", "", "invalido", "", 100000, 999999, 999999);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/empleados", jsonEntity(json), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, List<String>> body = objectMapper.readValue(
                response.getBody(), new TypeReference<Map<String, List<String>>>() {});
        assertTrue(body.get("errores").size() >= 3, "Debe reportar al menos 3 errores");
    }

    // ==================== DELETE ====================

    @Test
    @DisplayName("DELETE debe eliminar empleado existente y retornar 200")
    void delete_existente_retorna200() throws Exception {
        insertarEmpleado("Juan", "12345678-5");

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/empleados?id=1", HttpMethod.DELETE, null, String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    @DisplayName("DELETE debe retornar 404 si el empleado no existe")
    void delete_noExistente_retorna404() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/empleados?id=999", HttpMethod.DELETE, null, String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("DELETE debe retornar 400 si no se envía id")
    void delete_sinId_retorna400() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/empleados", HttpMethod.DELETE, null, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("DELETE debe retornar 400 si el id no es numérico")
    void delete_idNoNumerico_retorna400() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/empleados?id=abc", HttpMethod.DELETE, null, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
