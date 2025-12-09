/*
 * ================================================================================
 * ARCHIVO: ReservaRepository.java
 * PROPOSITO: Repositorio que gestiona las operaciones de base de datos para reservas
 * FUNCIONALIDAD: Implementa métodos CRUD con control de errores y consultas externalizadas
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import gm1_3.es.uco.pw.practica1.model.domain.Reserva;

/**
 * Repositorio para gestionar operaciones CRUD de reservas.
 * Las consultas SQL se leen desde el fichero sql.properties.
 */
@Repository
@PropertySource("classpath:sql.properties")
public class ReservaRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Consultas SQL cargadas desde sql.properties
    @Value("${sql.reserva.findAll}")
    private String sqlFindAll;

    @Value("${sql.reserva.findById}")
    private String sqlFindById;

    @Value("${sql.reserva.insert}")
    private String sqlInsert;

    @Value("${sql.reserva.update}")
    private String sqlUpdate;

    @Value("${sql.reserva.delete}")
    private String sqlDelete;

    /**
     * Obtiene todas las reservas de la base de datos.
     * @return Lista de reservas o lista vacía si hay error
     */
    public List<Reserva> findAllReservas() {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindAll, "SQL query 'sql.reserva.findAll' no configurada"), new ReservaRowMapper());
        } catch (DataAccessException e) {
            System.err.println("Error al obtener todas las reservas: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Busca una reserva por su ID.
     * @param id ID de la reserva
     * @return Reserva encontrada o null si no existe o hay error
     */
    public Reserva findReservaById(int id) {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindById, "SQL query 'sql.reserva.findById' no configurada"), new ReservaRowMapper(), id);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró reserva con ID = " + id);
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar reserva por ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Inserta una nueva reserva en la base de datos.
     * @param reserva Objeto Reserva con los datos a insertar
     * @return Número de filas insertadas (1 si éxito, 0 si error)
     */
    public int addReserva(Reserva reserva) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlInsert, "SQL query 'sql.reserva.insert' no configurada"),
                    reserva.getReservaId(),
                    reserva.getDni(),
                    reserva.getMatricula(),
                    reserva.getFecha(),
                    reserva.getPlazas(),
                    reserva.getProposito(),
                    reserva.getPrecio());
        } catch (DataAccessException e) {
            System.err.println("Error al insertar reserva: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Actualiza una reserva existente en la base de datos.
     * @param reserva Objeto Reserva con los datos actualizados
     * @return Número de filas actualizadas (1 si éxito, 0 si error)
     */
    public int updateReserva(Reserva reserva) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlUpdate, "SQL query 'sql.reserva.update' no configurada"),
                    reserva.getDni(),
                    reserva.getMatricula(),
                    reserva.getFecha(),
                    reserva.getPlazas(),
                    reserva.getProposito(),
                    reserva.getPrecio(),
                    reserva.getReservaId());
        } catch (DataAccessException e) {
            System.err.println("Error al actualizar reserva: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Elimina una reserva de la base de datos.
     * @param id ID de la reserva a eliminar
     * @return Número de filas eliminadas
     */
    public int deleteReserva(int id) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlDelete, "SQL query 'sql.reserva.delete' no configurada"), id);
        } catch (DataAccessException e) {
            System.err.println("Error al eliminar reserva: " + e.getMessage());
            return 0;
        }
    }

    /**
     * RowMapper para convertir filas del ResultSet a objetos Reserva.
     */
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
