package gm1_3.es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.lang.NonNull;

import gm1_3.es.uco.pw.practica1.model.domain.Patron;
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
        String sql = "INSERT INTO Patron (dniPatron, nombre, apellidos, fechaNacimiento, fechaTitulo) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                patron.getDniPatron(),
                patron.getNombre(),
                patron.getApellidos(),
                patron.getFechaNacimiento(),
                patron.getFechaTitulo());
    }

    // -----------------------------------
    // READ
    // -----------------------------------
    public List<Patron> findAll() {
        String sql = "SELECT * FROM Patron";
        return jdbcTemplate.query(sql, new PatronRowMapper());
    }

    public Patron findByDni(String dniPatron) {
        String sql = "SELECT * FROM Patron WHERE dniPatron = ?";
        return jdbcTemplate.queryForObject(sql, new PatronRowMapper(), dniPatron);
    }

    // -----------------------------------
    // UPDATE
    // -----------------------------------
    public int updatePatron(Patron patron) {
        String sql = "UPDATE Patron SET nombre = ?, apellidos = ?, fechaNacimiento = ?, fechaTitulo = ? WHERE dniPatron = ?";
        return jdbcTemplate.update(sql,
                patron.getNombre(),
                patron.getApellidos(),
                patron.getFechaNacimiento(),
                patron.getFechaTitulo(),
                patron.getDniPatron());
    }

    // -----------------------------------
    // DELETE
    // -----------------------------------
    public int deletePatron(String dniPatron) {
        String sql = "DELETE FROM Patron WHERE dniPatron = ?";
        return jdbcTemplate.update(sql, dniPatron);
    }

    // -----------------------------------
    // ROW MAPPER
    // -----------------------------------
    private static class PatronRowMapper implements RowMapper<Patron> {
        @Override

        public Patron mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Patron patron = new Patron();
            patron.setDniPatron(rs.getString("dniPatron"));
            patron.setNombre(rs.getString("nombre"));
            patron.setApellidos(rs.getString("apellidos"));
            patron.setFechaNacimiento(rs.getDate("fechaNacimiento").toLocalDate());
            
            java.sql.Date fechaTituloSql = rs.getDate("fechaTitulo");
            patron.setFechaTitulo(fechaTituloSql != null ? fechaTituloSql.toLocalDate() : null);

            return patron;
        }


    }
}