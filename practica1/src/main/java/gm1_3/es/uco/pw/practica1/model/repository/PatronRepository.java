package gm1_3.es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.lang.NonNull;

import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;

/**
 * Repositorio para la entidad Patron.
 * Gestiona las operaciones CRUD usando JdbcTemplate.
 */
@Repository
public class PatronRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // -----------------------------------
    // CRUD - CREATE
    // -----------------------------------
    public int addPatron(Patron patron) {
        String sql = "INSERT INTO PATRON (dni_patron, nombre, apellidos, fecha_nacimiento, fecha_titulo, tipo) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                patron.getDniPatron(),
                patron.getNombre(),
                patron.getApellidos(),
                patron.getFechaNacimiento(),
                patron.getFechaTitulo(),
                patron.getTipo());
    }

    /**
     * Crea un registro de patrón de tipo "socio" a partir de un socio existente
     * @param socio Socio que tiene título de patrón
     * @return número de filas afectadas
     */
    public int createPatronSocio(Socio socio) {
        String sql = "INSERT INTO PATRON (dni_patron, nombre, apellidos, fecha_nacimiento, fecha_titulo, tipo) VALUES (?, ?, ?, ?, ?, 'socio')";
        // Usamos la fecha actual como fecha de título
        return jdbcTemplate.update(sql,
                socio.getDni(),
                socio.getNombre(),
                socio.getApellidos(),
                socio.getFechaNacimiento(),
                java.time.LocalDate.now());
    }

    // -----------------------------------
    // READ
    // -----------------------------------
    public List<Patron> findAll() {
        String sql = "SELECT * FROM PATRON";
        return jdbcTemplate.query(sql, new PatronRowMapper());
    }

    public Patron findByDni(String dniPatron) {
        String sql = "SELECT * FROM PATRON WHERE dni_patron = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new PatronRowMapper(), dniPatron);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró Patrón con dni_patron = " + dniPatron);
            return null;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Patron findByDniPatron(String dniPatron) {
        return findByDni(dniPatron);
    }

    /**
     * Verifica si existe un patrón con el DNI especificado
     * @param dni DNI a verificar
     * @return true si existe, false en caso contrario
     */
    public boolean existsPatronByDni(String dni) {
        String sql = "SELECT COUNT(*) FROM PATRON WHERE dni_patron = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, dni);
        return count != null && count > 0;
    }

    public List<Patron> findPatronesByTipo(String tipo) {
        String sql = "SELECT * FROM PATRON WHERE tipo = ?";
        try {
            return jdbcTemplate.query(sql, new PatronRowMapper(), tipo);
        } catch (DataAccessException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public Patron findAvailablePatron() {
        // Obtiene patrones de tipo "empleado" que NO tienen embarcación asignada
        String sql = "SELECT p.* FROM PATRON p " +
                     "WHERE p.tipo = 'empleado' " +
                     "AND p.dni_patron NOT IN (SELECT patron_id FROM EMBARCACION WHERE patron_id IS NOT NULL) " +
                     "LIMIT 1";
        try {
            return jdbcTemplate.queryForObject(sql, new PatronRowMapper());
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Patron> findAvailablePatrones() {
        String sql = "SELECT p.* FROM PATRON p " +
                     "WHERE p.tipo = 'empleado' " +
                     "AND p.dni_patron NOT IN (SELECT patron_id FROM EMBARCACION WHERE patron_id IS NOT NULL)";
        try {
            return jdbcTemplate.query(sql, new PatronRowMapper());
        } catch (DataAccessException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // -----------------------------------
    // UPDATE
    // -----------------------------------
    public int updatePatron(Patron patron) {
        String sql = "UPDATE PATRON SET nombre = ?, apellidos = ?, fecha_nacimiento = ?, fecha_titulo = ?, tipo = ? WHERE dni_patron = ?";
        return jdbcTemplate.update(sql,
                patron.getNombre(),
                patron.getApellidos(),
                patron.getFechaNacimiento(),
                patron.getFechaTitulo(),
                patron.getTipo(),
                patron.getDniPatron());
    }

    // -----------------------------------
    // DELETE
    // -----------------------------------
    public int deletePatron(String dniPatron) {
        String sql = "DELETE FROM PATRON WHERE dni_patron = ?";
        return jdbcTemplate.update(sql, dniPatron);
    }

    // -----------------------------------
    // ROW MAPPER
    // -----------------------------------
    private static class PatronRowMapper implements RowMapper<Patron> {
        @Override
        public Patron mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Patron patron = new Patron();
            patron.setDniPatron(rs.getString("dni_patron"));
            patron.setNombre(rs.getString("nombre"));
            patron.setApellidos(rs.getString("apellidos"));
            if (rs.getDate("fecha_nacimiento") != null) {
                patron.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
            }
            if (rs.getDate("fecha_titulo") != null) {
                patron.setFechaTitulo(rs.getDate("fecha_titulo").toLocalDate());
            }
            patron.setTipo(rs.getString("tipo"));

            return patron;
        }
    }
}
