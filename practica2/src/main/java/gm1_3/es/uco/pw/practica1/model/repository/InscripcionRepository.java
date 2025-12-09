/*
 * ================================================================================
 * ARCHIVO: InscripcionRepository.java
 * PROPOSITO: Repositorio que gestiona las operaciones de base de datos para inscripciones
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

import gm1_3.es.uco.pw.practica1.model.domain.Inscripcion;

/**
 * Repositorio para gestionar operaciones CRUD de inscripciones.
 * Las consultas SQL se leen desde el fichero sql.properties.
 */
@Repository
@PropertySource("classpath:sql.properties")
public class InscripcionRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Consultas SQL cargadas desde sql.properties
    @Value("${sql.inscripcion.findAll}")
    private String sqlFindAll;

    @Value("${sql.inscripcion.findById}")
    private String sqlFindById;

    @Value("${sql.inscripcion.insert}")
    private String sqlInsert;

    @Value("${sql.inscripcion.update}")
    private String sqlUpdate;

    @Value("${sql.inscripcion.delete}")
    private String sqlDelete;

    /**
     * Obtiene todas las inscripciones de la base de datos.
     * @return Lista con todas las inscripciones o lista vacía si hay error
     */
    public List<Inscripcion> findAllInscripciones() {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindAll, "SQL query 'sql.inscripcion.findAll' no configurada"), new InscripcionRowMapper());
        } catch (DataAccessException e) {
            System.err.println("Error al obtener todas las inscripciones: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Busca una inscripción específica por su ID.
     * @param id ID de la inscripción a buscar
     * @return Objeto Inscripcion si existe, null si no existe o hay error
     */
    public Inscripcion findInscripcionById(int id) {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindById, "SQL query 'sql.inscripcion.findById' no configurada"), new InscripcionRowMapper(), id);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró inscripción con ID = " + id);
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar inscripción por ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Inserta una nueva inscripción en la base de datos.
     * @param inscripcion Objeto Inscripcion con los datos a insertar
     * @return número de filas afectadas por la inserción
     */
    public int addInscripcion(Inscripcion inscripcion) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlInsert, "SQL query 'sql.inscripcion.insert' no configurada"),
                    inscripcion.getInscripcionId(),
                    inscripcion.getTipo(),
                    inscripcion.getCuota(),
                    inscripcion.getFechaCreacion());
        } catch (DataAccessException e) {
            System.err.println("Error al insertar inscripción: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Actualiza una inscripción existente.
     * @param inscripcion Objeto Inscripcion con los datos actualizados
     * @return número de filas afectadas por la actualización
     */
    public int updateInscripcion(Inscripcion inscripcion) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlUpdate, "SQL query 'sql.inscripcion.update' no configurada"),
                    inscripcion.getTipo(),
                    inscripcion.getCuota(),
                    inscripcion.getFechaCreacion(),
                    inscripcion.getInscripcionId());
        } catch (DataAccessException e) {
            System.err.println("Error al actualizar inscripción: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Elimina una inscripción de la base de datos.
     * @param id ID de la inscripción a eliminar
     * @return número de filas afectadas por la eliminación
     */
    public int deleteInscripcion(int id) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlDelete, "SQL query 'sql.inscripcion.delete' no configurada"), id);
        } catch (DataAccessException e) {
            System.err.println("Error al eliminar inscripción: " + e.getMessage());
            return 0;
        }
    }

    /**
     * RowMapper para convertir filas del ResultSet a objetos Inscripcion.
     */
    private static class InscripcionRowMapper implements RowMapper<Inscripcion> {
        @Override
        public Inscripcion mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Inscripcion inscripcion = new Inscripcion();
            inscripcion.setInscripcionId(rs.getInt("inscripcion_id"));
            inscripcion.setTipo(rs.getString("tipo"));
            if (rs.getDate("fecha_creacion") != null) {
                inscripcion.setFechaCreacion(rs.getDate("fecha_creacion").toLocalDate());
            }
            inscripcion.setCuota(rs.getFloat("cuota"));
            return inscripcion;
        }
    }
}
