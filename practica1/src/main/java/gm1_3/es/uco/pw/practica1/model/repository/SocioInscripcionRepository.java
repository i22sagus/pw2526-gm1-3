package gm1_3.es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import gm1_3.es.uco.pw.practica1.model.domain.Inscripcion;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;

@Repository
public class SocioInscripcionRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // -------------------------------
    // INSCRIPCIONES
    // -------------------------------

    public List<Inscripcion> findAllInscripciones() {
        String sql = "SELECT * FROM `Inscripcion`";
        return jdbcTemplate.query(sql, new InscripcionRowMapper());
    }

    public Inscripcion findInscripcionById(int id) {
        String sql = "SELECT * FROM `Inscripcion` WHERE `inscripcionId` = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new InscripcionRowMapper(), id);
        } catch (DataAccessException e) {
            return null;
        }
    }

    public int addInscripcion(Inscripcion inscripcion) {
        String sql = "INSERT INTO `Inscripcion` (`inscripcionId`, `tipo`, `cuota`, `fechaCreacion`) VALUES (?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                inscripcion.getInscripcionId(),
                inscripcion.getTipo(),
                inscripcion.getCuota(),
                inscripcion.getFechaCreacion());
    }

    public int updateInscripcion(Inscripcion inscripcion) {
        String sql = "UPDATE `Inscripcion` SET `tipo` = ?, `cuota` = ?, `fechaCreacion` = ? WHERE `inscripcionId` = ?";
        return jdbcTemplate.update(sql,
                inscripcion.getTipo(),
                inscripcion.getCuota(),
                inscripcion.getFechaCreacion(),
                inscripcion.getInscripcionId());
    }

    public int deleteInscripcion(int id) {
        String sql = "DELETE FROM `Inscripcion` WHERE `inscripcionId` = ?";
        return jdbcTemplate.update(sql, id);
    }

    // -------------------------------
    // SOCIOS
    // -------------------------------

    public List<Socio> findAllSocios() {
        String sql = "SELECT * FROM `SOCIO`"; // tu tabla se llama SOCIO
        return jdbcTemplate.query(sql, new SocioRowMapper());
    }

    /*public Socio findSocioByDni(String dni) {
        String sql = "SELECT * FROM `SOCIO` WHERE `dni` = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new SocioRowMapper(), dni);
        } catch (DataAccessException e) {
            return null;
        }
    }*/

    public Socio findSocioByDni(String dni) {
        String sql = "SELECT * FROM SOCIO WHERE TRIM(LOWER(dni)) = LOWER(?)";
        try {
            return jdbcTemplate.queryForObject(sql, new SocioRowMapper(), dni.trim());
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró socio con dni=" + dni);
            return null;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }


    public List<Socio> findSociosByInscripcion(int inscripcionId) {
        String sql = "SELECT * FROM `SOCIO` WHERE `inscripcionId` = ?";
        return jdbcTemplate.query(sql, new SocioRowMapper(), inscripcionId);
    }

    public int addSocio(Socio socio) {
        String sql = "INSERT INTO `SOCIO` (`dni`, `nombre`, `apellidos`, `fechaNacimiento`, `direccion`, `fechaAlta`, `tituloPatron`, `esTitular`, `inscripcionId`) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                socio.getDni(),
                socio.getNombre(),
                socio.getApellidos(),
                socio.getFechaNacimiento(),
                socio.getDireccion(),
                socio.getFechaAlta(),
                socio.isTituloPatron(),
                socio.isEsTitular(),
                socio.getInscripcionId());
    }

    public int updateSocio(Socio socio) {
        String sql = "UPDATE `SOCIO` SET `nombre` = ?, `apellidos` = ?, `fechaNacimiento` = ?, `direccion` = ?, " +
                     "`fechaAlta` = ?, `tituloPatron` = ?, `esTitular` = ?, `inscripcionId` = ? WHERE `dni` = ?";
        return jdbcTemplate.update(sql,
                socio.getNombre(),
                socio.getApellidos(),
                socio.getFechaNacimiento(),
                socio.getDireccion(),
                socio.getFechaAlta(),
                socio.isTituloPatron(),
                socio.isEsTitular(),
                socio.getInscripcionId(),
                socio.getDni());
    }

    public int deleteSocio(String dni) {
        String sql = "DELETE FROM `SOCIO` WHERE `dni` = ?";
        return jdbcTemplate.update(sql, dni);
    }

    // -------------------------------
    // ROW MAPPERS
    // -------------------------------

    private static class InscripcionRowMapper implements RowMapper<Inscripcion> {
        @Override
        public Inscripcion mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Inscripcion inscripcion = new Inscripcion();
            inscripcion.setInscripcionId(rs.getInt("inscripcionId"));
            inscripcion.setTipo(rs.getString("tipo"));
            // fechaCreacion puede ser null → comprobar
            if (rs.getDate("fechaCreacion") != null) {
                inscripcion.setFechaCreacion(rs.getDate("fechaCreacion").toLocalDate());
            }
            inscripcion.setCuota(rs.getFloat("cuota"));
            return inscripcion;
        }
    }

    private static class SocioRowMapper implements RowMapper<Socio> {
        @Override
        public Socio mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Socio socio = new Socio();
            socio.setDni(rs.getString("dni"));
            socio.setNombre(rs.getString("nombre"));
            socio.setApellidos(rs.getString("apellidos"));
            if (rs.getDate("fecha_nacimiento") != null) {
                socio.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
            }
            socio.setDireccion(rs.getString("direccion"));
            if (rs.getDate("fecha_alta") != null) {
                socio.setFechaAlta(rs.getDate("fecha_alta").toLocalDate());
            }
            socio.setTituloPatron(rs.getBoolean("titulo_patron"));
            socio.setEsTitular(rs.getBoolean("es_titular"));
            socio.setInscripcionId(rs.getInt("inscripcion_id"));
            return socio;
        }
    }
}
