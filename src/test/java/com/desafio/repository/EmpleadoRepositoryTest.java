package com.desafio.repository;

import com.desafio.model.Empleado;
import org.junit.jupiter.api.*;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EmpleadoRepository")
class EmpleadoRepositoryTest {

    private EmbeddedDatabase dataSource;
    private EmpleadoRepository repository;

    @BeforeEach
    void setUp() {
        dataSource = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .addScript("schema.sql")
                .build();
        repository = new EmpleadoRepository(dataSource);
    }

    @AfterEach
    void tearDown() {
        dataSource.shutdown();
    }

    private Empleado crearEmpleado(String nombre, String apellido, String rut,
                                    String cargo, int salario, int bono, int descuentos) {
        return new Empleado(nombre, apellido, rut, cargo,
                new BigDecimal(salario), new BigDecimal(bono), new BigDecimal(descuentos));
    }

    // ==================== save ====================

    @Test
    @DisplayName("save debe guardar empleado y asignar ID autogenerado")
    void save_empleadoValido_asignaId() {
        Empleado emp = crearEmpleado("Juan", "Pérez", "12345678-5", "Dev", 800000, 100000, 50000);

        Empleado guardado = repository.save(emp);

        assertNotNull(guardado.getId());
        assertTrue(guardado.getId() > 0);
    }

    @Test
    @DisplayName("save debe persistir todos los campos correctamente")
    void save_empleadoValido_persisteCampos() {
        Empleado emp = crearEmpleado("María", "González", "11111111-1", "Analista", 600000, 50000, 30000);

        Empleado guardado = repository.save(emp);
        Optional<Empleado> encontrado = repository.findById(guardado.getId());

        assertTrue(encontrado.isPresent());
        Empleado e = encontrado.get();
        assertEquals("María", e.getNombre());
        assertEquals("González", e.getApellido());
        assertEquals("11111111-1", e.getRut());
        assertEquals("Analista", e.getCargo());
        assertEquals(0, new BigDecimal(600000).compareTo(e.getSalarioBase()));
        assertEquals(0, new BigDecimal(50000).compareTo(e.getBono()));
        assertEquals(0, new BigDecimal(30000).compareTo(e.getDescuentos()));
    }

    // ==================== findAll ====================

    @Test
    @DisplayName("findAll debe retornar lista vacía cuando no hay empleados")
    void findAll_sinEmpleados_retornaListaVacia() {
        List<Empleado> empleados = repository.findAll();

        assertTrue(empleados.isEmpty());
    }

    @Test
    @DisplayName("findAll debe retornar todos los empleados guardados")
    void findAll_conEmpleados_retornaTodos() {
        repository.save(crearEmpleado("Juan", "Pérez", "12345678-5", "Dev", 800000, 0, 0));
        repository.save(crearEmpleado("María", "López", "11111111-1", "QA", 500000, 0, 0));

        List<Empleado> empleados = repository.findAll();

        assertEquals(2, empleados.size());
    }

    // ==================== findById ====================

    @Test
    @DisplayName("findById debe retornar empleado existente")
    void findById_existente_retornaEmpleado() {
        Empleado guardado = repository.save(
                crearEmpleado("Juan", "Pérez", "12345678-5", "Dev", 800000, 0, 0));

        Optional<Empleado> encontrado = repository.findById(guardado.getId());

        assertTrue(encontrado.isPresent());
        assertEquals("Juan", encontrado.get().getNombre());
    }

    @Test
    @DisplayName("findById debe retornar vacío si no existe")
    void findById_noExistente_retornaVacio() {
        Optional<Empleado> encontrado = repository.findById(999L);

        assertFalse(encontrado.isPresent());
    }

    // ==================== existsByRut ====================

    @Test
    @DisplayName("existsByRut debe retornar true si el RUT existe")
    void existsByRut_rutExistente_retornaTrue() {
        repository.save(crearEmpleado("Juan", "Pérez", "12345678-5", "Dev", 800000, 0, 0));

        assertTrue(repository.existsByRut("12345678-5"));
    }

    @Test
    @DisplayName("existsByRut debe retornar false si el RUT no existe")
    void existsByRut_rutNoExistente_retornaFalse() {
        assertFalse(repository.existsByRut("99999999-9"));
    }

    // ==================== deleteById ====================

    @Test
    @DisplayName("deleteById debe eliminar empleado existente y retornar true")
    void deleteById_existente_eliminaYRetornaTrue() {
        Empleado guardado = repository.save(
                crearEmpleado("Juan", "Pérez", "12345678-5", "Dev", 800000, 0, 0));

        boolean resultado = repository.deleteById(guardado.getId());

        assertTrue(resultado);
        assertFalse(repository.findById(guardado.getId()).isPresent());
    }

    @Test
    @DisplayName("deleteById debe retornar false si el empleado no existe")
    void deleteById_noExistente_retornaFalse() {
        boolean resultado = repository.deleteById(999L);

        assertFalse(resultado);
    }

    @Test
    @DisplayName("deleteById no debe afectar otros empleados")
    void deleteById_existente_noAfectaOtros() {
        repository.save(crearEmpleado("Juan", "Pérez", "12345678-5", "Dev", 800000, 0, 0));
        Empleado segundo = repository.save(
                crearEmpleado("María", "López", "11111111-1", "QA", 500000, 0, 0));

        repository.deleteById(segundo.getId());

        assertEquals(1, repository.findAll().size());
        assertTrue(repository.existsByRut("12345678-5"));
    }
}
