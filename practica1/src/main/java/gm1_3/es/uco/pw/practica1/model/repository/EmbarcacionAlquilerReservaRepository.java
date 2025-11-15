package gm1_3.es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Reserva;
import gm1_3.es.uco.pw.practica1.model.domain.Viajan;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.lang.NonNull;


@Repository
public class EmbarcacionAlquilerReservaRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // -------------------------------
    // EMBARCACIONES
    // -------------------------------

    public List<Embarcacion> findAllEmbarcaciones() {
        String sql = "SELECT * FROM EMBARCACION";
        return jdbcTemplate.query(sql, new EmbarcacionRowMapper());
    }

    public Embarcacion findEmbarcacionByMatricula(String matricula) {
        String sql = "SELECT * FROM EMBARCACION WHERE matricula = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new EmbarcacionRowMapper(), matricula);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró embarcación con matrícula = " + matricula);
            return null;
        }
    }

    public Embarcacion findEmbarcacionByPatron(String dniPatron) {
        String sql = "SELECT * FROM EMBARCACION WHERE patron_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new EmbarcacionRowMapper(), dniPatron);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public int addEmbarcacion(Embarcacion embarcacion) {
        String sql = "INSERT INTO EMBARCACION (matricula, tipo, nombre, plazas, eslora, manga, calado, patron_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                embarcacion.getMatricula(),
                embarcacion.getTipo(),
                embarcacion.getNombre(),
                embarcacion.getPlazas(),
                embarcacion.getEslora(),
                embarcacion.getManga(),
                embarcacion.getCalado(),
                embarcacion.getPatronId());
    }

    public int updateEmbarcacion(Embarcacion embarcacion) {
        String sql = "UPDATE EMBARCACION SET tipo = ?, nombre = ?, plazas = ?, eslora = ?, manga = ?, calado = ?, patron_id = ? WHERE matricula = ?";
        return jdbcTemplate.update(sql,
                embarcacion.getTipo(),
                embarcacion.getNombre(),
                embarcacion.getPlazas(),
                embarcacion.getEslora(),
                embarcacion.getManga(),
                embarcacion.getCalado(),
                embarcacion.getPatronId(),
                embarcacion.getMatricula());
    }

    public int updatePatronEmbarcacion(String matricula, String patronId) {
        String sql = "UPDATE EMBARCACION SET patron_id = ? WHERE matricula = ?";
        return jdbcTemplate.update(sql, patronId, matricula);
    }

    public int deleteEmbarcacion(String matricula) {
        String sql = "DELETE FROM Embarcacion WHERE matricula = ?";
        return jdbcTemplate.update(sql, matricula);
    }

    // -------------------------------
    // ALQUILERES
    // -------------------------------

    public List<Alquiler> findAllAlquileres() {
        String sql = "SELECT * FROM ALQUILER";
        return jdbcTemplate.query(sql, new AlquilerRowMapper());
    }

    public Alquiler findAlquilerById(int id) {
        String sql = "SELECT * FROM ALQUILER WHERE alquiler_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new AlquilerRowMapper(), id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public int addAlquiler(Alquiler alquiler) {
        String sql = "INSERT INTO ALQUILER (alquiler_id, inscripcion_id, matricula, fecha_inicio, fecha_fin, plazas, precio_total, patron_original_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                alquiler.getAlquilerId(),
                alquiler.getInscripcionId(),
                alquiler.getMatricula(),
                alquiler.getFechaInicio(),
                alquiler.getFechaFin(),
                alquiler.getPlazas(),
                alquiler.getPrecioTotal(),
                alquiler.getPatronOriginalId());
    }

    public int updateAlquiler(Alquiler alquiler) {
        String sql = "UPDATE ALQUILER SET inscripcion_id = ?, matricula = ?, fecha_inicio = ?, fecha_fin = ?, plazas = ?, precio_total = ? WHERE alquiler_id = ?";
        return jdbcTemplate.update(sql,
                alquiler.getInscripcionId(),
                alquiler.getMatricula(),
                alquiler.getFechaInicio(),
                alquiler.getFechaFin(),
                alquiler.getPlazas(),
                alquiler.getPrecioTotal(),
                alquiler.getAlquilerId());
    }

    public int deleteAlquiler(int id) {
        String sql = "DELETE FROM ALQUILER WHERE alquiler_id = ?";
        return jdbcTemplate.update(sql, id);
    }

    // -------------------------------
    // RESERVAS
    // -------------------------------

    public List<Reserva> findAllReservas() {
        String sql = "SELECT * FROM RESERVA ";
        return jdbcTemplate.query(sql, new ReservaRowMapper());
    }

    public Reserva findReservaById(int id) {
        String sql = "SELECT * FROM RESERVA WHERE reserva_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new ReservaRowMapper(), id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public int addReserva(Reserva reserva) {
        String sql = "INSERT INTO RESERVA (reserva_id, dni, matricula, fecha, plazas, proposito, precio) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                reserva.getReservaId(),
                reserva.getDni(),
                reserva.getMatricula(),
                reserva.getFecha(),
                reserva.getPlazas(),
                reserva.getProposito(),
                reserva.getPrecio());
    }

    public int updateReserva(Reserva reserva) {
        String sql = "UPDATE RESERVA SET dni = ?, matricula = ?, fecha = ?, plazas = ?, proposito = ?, precio = ? WHERE reserva_id = ?";
        return jdbcTemplate.update(sql,
                reserva.getDni(),
                reserva.getMatricula(),
                reserva.getFecha(),
                reserva.getPlazas(),
                reserva.getProposito(),
                reserva.getPrecio(),
                reserva.getReservaId());
    }

    public int deleteReserva(int id) {
        String sql = "DELETE FROM RESERVA WHERE reserva_id = ?";
        return jdbcTemplate.update(sql, id);
    }

    // -------------------------------
    // VIAJAN (Relación N:M entre SOCIO y ALQUILER)
    // -------------------------------

    /**
     * Añade un viajero a un alquiler
     */
    public int addViajero(String dni, int alquilerId) {
        String sql = "INSERT INTO VIAJAN (dni, alquiler_id) VALUES (?, ?)";
        return jdbcTemplate.update(sql, dni, alquilerId);
    }

    /**
     * Elimina un viajero de un alquiler
     */
    public int removeViajero(String dni, int alquilerId) {
        String sql = "DELETE FROM VIAJAN WHERE dni = ? AND alquiler_id = ?";
        return jdbcTemplate.update(sql, dni, alquilerId);
    }

    /**
     * Obtiene los DNIs de todos los viajeros de un alquiler
     */
    public List<String> findDnisViajerosEnAlquiler(int alquilerId) {
        String sql = "SELECT dni FROM VIAJAN WHERE alquiler_id = ?";
        return jdbcTemplate.queryForList(sql, String.class, alquilerId);
    }

    /**
     * Verifica si un socio ya está registrado como viajero en un alquiler
     */
    public boolean existeViajero(String dni, int alquilerId) {
        String sql = "SELECT COUNT(*) FROM VIAJAN WHERE dni = ? AND alquiler_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, dni, alquilerId);
        return count != null && count > 0;
    }

    /**
     * Cuenta el número de viajeros en un alquiler
     */
    public int countViajerosEnAlquiler(int alquilerId) {
        String sql = "SELECT COUNT(*) FROM VIAJAN WHERE alquiler_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, alquilerId);
        return count != null ? count : 0;
    }

    // -------------------------------
    // ROW MAPPERS
    // -------------------------------

    private static class EmbarcacionRowMapper implements RowMapper<Embarcacion> {
        @Override
        public Embarcacion mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Embarcacion e = new Embarcacion();
            e.setMatricula(rs.getString("matricula"));
            e.setTipo(rs.getString("tipo"));
            e.setNombre(rs.getString("nombre"));
            e.setPlazas(rs.getInt("plazas"));
            e.setEslora(rs.getFloat("eslora"));
            e.setManga(rs.getFloat("manga"));
            e.setCalado(rs.getFloat("calado"));
            e.setPatronId(rs.getString("patron_id"));
            return e;
        }
    }

    private static class AlquilerRowMapper implements RowMapper<Alquiler> {
        @Override
        public Alquiler mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Alquiler a = new Alquiler();
            a.setAlquilerId(rs.getInt("alquiler_id"));
            a.setInscripcionId(rs.getInt("inscripcion_id"));
            a.setMatricula(rs.getString("matricula"));
            if (rs.getDate("fecha_inicio") != null)
                a.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
            if (rs.getDate("fecha_fin") != null)
                a.setFechaFin(rs.getDate("fecha_fin").toLocalDate());
            a.setPlazas(rs.getInt("plazas"));
            a.setPrecioTotal(rs.getFloat("precio_total"));
            String patronOriginal = rs.getString("patron_original_id");
            if (patronOriginal != null) {
                a.setPatronOriginalId(patronOriginal);
            }
            return a;
        }
    }

    private static class ReservaRowMapper implements RowMapper<Reserva> {
        @Override
        public Reserva mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Reserva r = new Reserva();
            r.setReservaId(rs.getInt("reserva_id"));
            r.setDni(rs.getString("dni"));
            r.setMatricula(rs.getString("matricula"));
            if (rs.getDate("fecha") != null)
                r.setFecha(rs.getDate("fecha").toLocalDate());
            r.setPlazas(rs.getInt("plazas"));
            r.setProposito(rs.getString("proposito"));
            r.setPrecio(rs.getFloat("precio"));
            return r;
        }
    }
}
