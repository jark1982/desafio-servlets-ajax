package com.desafio.repository;

import com.desafio.model.Empleado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class EmpleadoRepository {

    private static final Logger log = LoggerFactory.getLogger(EmpleadoRepository.class);

    private final DataSource dataSource;

    public EmpleadoRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Empleado> findAll() {
        List<Empleado> empleados = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, rut, cargo, salario_base, bono, descuentos FROM empleados ORDER BY id";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                empleados.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Error al listar empleados", e);
            throw new RuntimeException("Error al listar empleados", e);
        }

        log.info("Se encontraron {} empleados", empleados.size());
        return empleados;
    }

    public Optional<Empleado> findById(Long id) {
        String sql = "SELECT id, nombre, apellido, rut, cargo, salario_base, bono, descuentos FROM empleados WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Error al buscar empleado con id {}", id, e);
            throw new RuntimeException("Error al buscar empleado", e);
        }

        return Optional.empty();
    }

    public boolean existsByRut(String rut) {
        String sql = "SELECT COUNT(*) FROM empleados WHERE rut = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            log.error("Error al verificar RUT {}", rut, e);
            throw new RuntimeException("Error al verificar RUT", e);
        }
    }

    public Empleado save(Empleado empleado) {
        String sql = "INSERT INTO empleados (nombre, apellido, rut, cargo, salario_base, bono, descuentos) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getApellido());
            ps.setString(3, empleado.getRut());
            ps.setString(4, empleado.getCargo());
            ps.setBigDecimal(5, empleado.getSalarioBase());
            ps.setBigDecimal(6, empleado.getBono());
            ps.setBigDecimal(7, empleado.getDescuentos());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    empleado.setId(keys.getLong(1));
                }
            }

            log.info("Empleado creado con id {}", empleado.getId());
        } catch (SQLException e) {
            log.error("Error al guardar empleado", e);
            throw new RuntimeException("Error al guardar empleado", e);
        }

        return empleado;
    }

    public boolean deleteById(Long id) {
        String sql = "DELETE FROM empleados WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            int rows = ps.executeUpdate();
            log.info("Empleado con id {} eliminado: {}", id, rows > 0);
            return rows > 0;
        } catch (SQLException e) {
            log.error("Error al eliminar empleado con id {}", id, e);
            throw new RuntimeException("Error al eliminar empleado", e);
        }
    }

    private Empleado mapRow(ResultSet rs) throws SQLException {
        Empleado e = new Empleado();
        e.setId(rs.getLong("id"));
        e.setNombre(rs.getString("nombre"));
        e.setApellido(rs.getString("apellido"));
        e.setRut(rs.getString("rut"));
        e.setCargo(rs.getString("cargo"));
        e.setSalarioBase(rs.getBigDecimal("salario_base"));
        e.setBono(rs.getBigDecimal("bono"));
        e.setDescuentos(rs.getBigDecimal("descuentos"));
        return e;
    }
}
