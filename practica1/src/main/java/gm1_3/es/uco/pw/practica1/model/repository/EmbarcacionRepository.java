/*
 * ================================================================================
 * ARCHIVO: EmbarcacionRepository.java
 * PROPOSITO: Repositorio que gestiona las operaciones de base de datos para embarcaciones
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

import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;

/**
 * Repositorio para gestionar operaciones CRUD de embarcaciones.
 * Las consultas SQL se leen desde el fichero sql.properties.
 */
@Repository
@PropertySource("classpath:sql.properties")
public class EmbarcacionRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Consultas SQL cargadas desde sql.properties
    @Value("${sql.embarcacion.findAll}")
    private String sqlFindAll;

    @Value("${sql.embarcacion.findByMatricula}")
    private String sqlFindByMatricula;

    @Value("${sql.embarcacion.findByPatron}")
    private String sqlFindByPatron;

    @Value("${sql.embarcacion.insert}")
    private String sqlInsert;

    @Value("${sql.embarcacion.update}")
    private String sqlUpdate;

    @Value("${sql.embarcacion.updatePatron}")
    private String sqlUpdatePatron;

    @Value("${sql.embarcacion.delete}")
    private String sqlDelete;

    /**
     * Obtiene todas las embarcaciones de la base de datos.
     * @return Lista de embarcaciones o lista vacía si hay error
     */
    public List<Embarcacion> findAllEmbarcaciones() {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindAll, "SQL query 'sql.embarcacion.findAll' no configurada"), new EmbarcacionRowMapper());
        } catch (DataAccessException e) {
            System.err.println("Error al obtener todas las embarcaciones: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Busca una embarcación por su matrícula.
     * @param matricula Matrícula de la embarcación
     * @return Embarcación encontrada o null si no existe o hay error
     */
    public Embarcacion findEmbarcacionByMatricula(String matricula) {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindByMatricula, "SQL query 'sql.embarcacion.findByMatricula' no configurada"), new EmbarcacionRowMapper(), matricula);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró embarcación con matrícula = " + matricula);
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar embarcación por matrícula: " + e.getMessage());
            return null;
        }
    }

    /**
     * Busca una embarcación por el DNI del patrón asignado.
     * @param dniPatron DNI del patrón
     * @return Embarcación encontrada o null si no existe o hay error
     */
    public Embarcacion findEmbarcacionByPatron(String dniPatron) {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindByPatron, "SQL query 'sql.embarcacion.findByPatron' no configurada"), new EmbarcacionRowMapper(), dniPatron);
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar embarcación por patrón: " + e.getMessage());
            return null;
        }
    }

    /**
     * Inserta una nueva embarcación en la base de datos.
     * @param embarcacion Objeto Embarcación con los datos a insertar
     * @return Número de filas insertadas (1 si éxito, 0 si error)
     */
    public int addEmbarcacion(Embarcacion embarcacion) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlInsert, "SQL query 'sql.embarcacion.insert' no configurada"),
                    embarcacion.getMatricula(),
                    embarcacion.getTipo(),
                    embarcacion.getNombre(),
                    embarcacion.getPlazas(),
                    embarcacion.getEslora(),
                    embarcacion.getManga(),
                    embarcacion.getCalado(),
                    embarcacion.getPatronId());
        } catch (DataAccessException e) {
            System.err.println("Error al insertar embarcación: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Actualiza una embarcación existente en la base de datos.
     * @param embarcacion Objeto Embarcación con los datos actualizados
     * @return Número de filas actualizadas (1 si éxito, 0 si error)
     */
    public int updateEmbarcacion(Embarcacion embarcacion) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlUpdate, "SQL query 'sql.embarcacion.update' no configurada"),
                    embarcacion.getTipo(),
                    embarcacion.getNombre(),
                    embarcacion.getPlazas(),
                    embarcacion.getEslora(),
                    embarcacion.getManga(),
                    embarcacion.getCalado(),
                    embarcacion.getPatronId(),
                    embarcacion.getMatricula());
        } catch (DataAccessException e) {
            System.err.println("Error al actualizar embarcación: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Actualiza solo el patrón de una embarcación.
     * @param matricula Matrícula de la embarcación
     * @param patronId DNI del nuevo patrón
     * @return Número de filas actualizadas
     */
    public int updatePatronEmbarcacion(String matricula, String patronId) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlUpdatePatron, "SQL query 'sql.embarcacion.updatePatron' no configurada"), patronId, matricula);
        } catch (DataAccessException e) {
            System.err.println("Error al actualizar patrón de embarcación: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Elimina una embarcación de la base de datos.
     * @param matricula Matrícula de la embarcación a eliminar
     * @return Número de filas eliminadas
     */
    public int deleteEmbarcacion(String matricula) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlDelete, "SQL query 'sql.embarcacion.delete' no configurada"), matricula);
        } catch (DataAccessException e) {
            System.err.println("Error al eliminar embarcación: " + e.getMessage());
            return 0;
        }
    }

    /**
     * RowMapper para convertir filas del ResultSet a objetos Embarcacion.
     */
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
}
