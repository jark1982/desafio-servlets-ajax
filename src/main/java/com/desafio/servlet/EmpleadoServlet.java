package com.desafio.servlet;

import com.desafio.model.Empleado;
import com.desafio.repository.EmpleadoRepository;
import com.desafio.util.RutValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = "/api/empleados")
public class EmpleadoServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(EmpleadoServlet.class);
    private static final BigDecimal SALARIO_MINIMO = new BigDecimal("400000");
    private static final BigDecimal PORCENTAJE_BONO_MAXIMO = new BigDecimal("0.50");

    private EmpleadoRepository repository;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        WebApplicationContext ctx = WebApplicationContextUtils
                .getRequiredWebApplicationContext(getServletContext());
        this.repository = ctx.getBean(EmpleadoRepository.class);
        this.objectMapper = ctx.getBean(ObjectMapper.class);
        log.info("EmpleadoServlet inicializado correctamente");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.info("GET /api/empleados");
        List<Empleado> empleados = repository.findAll();
        enviarJson(resp, HttpServletResponse.SC_OK, empleados);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.info("POST /api/empleados");

        String body = req.getReader().lines().collect(Collectors.joining());
        Empleado empleado;

        try {
            empleado = objectMapper.readValue(body, Empleado.class);
        } catch (Exception e) {
            log.warn("JSON inválido recibido: {}", e.getMessage());
            enviarError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Collections.singletonList("El cuerpo de la petición no es un JSON válido"));
            return;
        }

        List<String> errores = validar(empleado);

        if (!errores.isEmpty()) {
            log.warn("Validación fallida: {}", errores);
            enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, errores);
            return;
        }

        empleado.setRut(RutValidator.normalizar(empleado.getRut()));
        Empleado guardado = repository.save(empleado);
        enviarJson(resp, HttpServletResponse.SC_CREATED, guardado);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idParam = req.getParameter("id");
        log.info("DELETE /api/empleados?id={}", idParam);

        if (idParam == null || idParam.trim().isEmpty()) {
            enviarError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Collections.singletonList("El parámetro 'id' es requerido"));
            return;
        }

        long id;
        try {
            id = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            enviarError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Collections.singletonList("El parámetro 'id' debe ser un número válido"));
            return;
        }

        boolean eliminado = repository.deleteById(id);

        if (eliminado) {
            Map<String, String> resultado = new HashMap<>();
            resultado.put("mensaje", "Empleado eliminado correctamente");
            enviarJson(resp, HttpServletResponse.SC_OK, resultado);
        } else {
            enviarError(resp, HttpServletResponse.SC_NOT_FOUND,
                    Collections.singletonList("No se encontró empleado con id " + id));
        }
    }

    private List<String> validar(Empleado empleado) {
        List<String> errores = new ArrayList<>();

        if (esVacio(empleado.getNombre())) {
            errores.add("El nombre es requerido");
        }
        if (esVacio(empleado.getApellido())) {
            errores.add("El apellido es requerido");
        }
        if (esVacio(empleado.getRut())) {
            errores.add("El RUT es requerido");
        } else if (!RutValidator.esValido(empleado.getRut())) {
            errores.add("El formato del RUT es inválido");
        } else if (repository.existsByRut(RutValidator.normalizar(empleado.getRut()))) {
            errores.add("Ya existe un empleado con el RUT ingresado");
        }
        if (esVacio(empleado.getCargo())) {
            errores.add("El cargo es requerido");
        }

        if (empleado.getSalarioBase() == null) {
            errores.add("El salario base es requerido");
        } else if (empleado.getSalarioBase().compareTo(SALARIO_MINIMO) < 0) {
            errores.add("El salario base no puede ser menor a $400,000");
        }

        if (empleado.getBono() == null) {
            empleado.setBono(BigDecimal.ZERO);
        }
        if (empleado.getDescuentos() == null) {
            empleado.setDescuentos(BigDecimal.ZERO);
        }

        if (empleado.getSalarioBase() != null && empleado.getBono() != null) {
            BigDecimal bonoMaximo = empleado.getSalarioBase().multiply(PORCENTAJE_BONO_MAXIMO);
            if (empleado.getBono().compareTo(bonoMaximo) > 0) {
                errores.add("El bono no puede superar el 50% del salario base");
            }
        }

        if (empleado.getSalarioBase() != null && empleado.getDescuentos() != null) {
            if (empleado.getDescuentos().compareTo(empleado.getSalarioBase()) > 0) {
                errores.add("Los descuentos no pueden ser mayores al salario base");
            }
        }

        return errores;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private void enviarJson(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(resp.getWriter(), data);
    }

    private void enviarError(HttpServletResponse resp, int status, List<String> errores) throws IOException {
        Map<String, Object> error = new HashMap<>();
        error.put("errores", errores);
        enviarJson(resp, status, error);
    }
}
