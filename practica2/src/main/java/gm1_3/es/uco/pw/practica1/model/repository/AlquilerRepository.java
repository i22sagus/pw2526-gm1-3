/*
 * ================================================================================
 * ARCHIVO: AlquilerRepository.java
 * PROPOSITO: Repositorio que gestiona las operaciones de base de datos para alquileres y viajeros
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

import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;

/**
 * Repositorio para gestionar operaciones CRUD de alquileres y viajeros.
 * Las consultas SQL se leen desde el fichero sql.properties.
 */
@Repository
@PropertySource("classpath:sql.properties")
public class AlquilerRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Consultas SQL para alquileres cargadas desde sql.properties
    @Value("${sql.alquiler.findAll}")
    private String sqlFindAll;

    @Value("${sql.alquiler.findById}")
    private String sqlFindById;

    @Value("${sql.alquiler.insert}")
    private String sqlInsert;

    @Value("${sql.alquiler.update}")
    private String sqlUpdate;

    @Value("${sql.alquiler.delete}")
    private String sqlDelete;

    // Consultas SQL para viajeros cargadas desde sql.properties
    @Value("${sql.viajero.insert}")
    private String sqlViajeroInsert;

    @Value("${sql.viajero.delete}")
    private String sqlViajeroDelete;

    @Value("${sql.viajero.findByAlquiler}")
    private String sqlViajeroFindByAlquiler;

    @Value("${sql.viajero.exists}")
    private String sqlViajeroExists;

    @Value("${sql.viajero.countByAlquiler}")
    private String sqlViajeroCountByAlquiler;

    // ==================== MÉTODOS DE ALQUILERES ====================

    /**
     * Obtiene todos los alquileres de la base de datos.
     * @return Lista de alquileres o lista vacía si hay error
     */
    public List<Alquiler> findAllAlquileres() {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindAll, "SQL query 'sql.alquiler.findAll' no configurada"), new AlquilerRowMapper());
        } catch (DataAccessException e) {
            System.err.println("Error al obtener todos los alquileres: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Busca un alquiler por su ID.
     * @param id ID del alquiler
     * @return Alquiler encontrado o null si no existe o hay error
     */
    public Alquiler findAlquilerById(int id) {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindById, "SQL query 'sql.alquiler.findById' no configurada"), new AlquilerRowMapper(), id);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró alquiler con ID = " + id);
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar alquiler por ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Inserta un nuevo alquiler en la base de datos.
     * @param alquiler Objeto Alquiler con los datos a insertar
     * @return Número de filas insertadas (1 si éxito, 0 si error)
     */
    public int addAlquiler(Alquiler alquiler) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlInsert, "SQL query 'sql.alquiler.insert' no configurada"),
                    alquiler.getAlquilerId(),
                    alquiler.getInscripcionId(),
                    alquiler.getMatricula(),
                    alquiler.getFechaInicio(),
                    alquiler.getFechaFin(),
                    alquiler.getPlazas(),
                    alquiler.getPrecioTotal(),
                    alquiler.getPatronOriginalId());
        } catch (DataAccessException e) {
            System.err.println("Error al insertar alquiler: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Actualiza un alquiler existente en la base de datos.
     * @param alquiler Objeto Alquiler con los datos actualizados
     * @return Número de filas actualizadas (1 si éxito, 0 si error)
     */
    public int updateAlquiler(Alquiler alquiler) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlUpdate, "SQL query 'sql.alquiler.update' no configurada"),
                    alquiler.getInscripcionId(),
                    alquiler.getMatricula(),
                    alquiler.getFechaInicio(),
                    alquiler.getFechaFin(),
                    alquiler.getPlazas(),
                    alquiler.getPrecioTotal(),
                    alquiler.getAlquilerId());
        } catch (DataAccessException e) {
            System.err.println("Error al actualizar alquiler: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Elimina un alquiler de la base de datos.
     * @param id ID del alquiler a eliminar
     * @return Número de filas eliminadas
     */
    public int deleteAlquiler(int id) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlDelete, "SQL query 'sql.alquiler.delete' no configurada"), id);
        } catch (DataAccessException e) {
            System.err.println("Error al eliminar alquiler: " + e.getMessage());
            return 0;
        }
    }

    // ==================== MÉTODOS DE VIAJEROS ====================

    /**
     * Añade un viajero (socio) a un alquiler.
     * @param dni DNI del socio
     * @param alquilerId ID del alquiler
     * @return Número de filas insertadas
     */
    public int addViajero(String dni, int alquilerId) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlViajeroInsert, "SQL query 'sql.viajero.insert' no configurada"), dni, alquilerId);
        } catch (DataAccessException e) {
            System.err.println("Error al añadir viajero: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Elimina un viajero de un alquiler.
     * @param dni DNI del socio
     * @param alquilerId ID del alquiler
     * @return Número de filas eliminadas
     */
    public int removeViajero(String dni, int alquilerId) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlViajeroDelete, "SQL query 'sql.viajero.delete' no configurada"), dni, alquilerId);
        } catch (DataAccessException e) {
            System.err.println("Error al eliminar viajero: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Obtiene los DNIs de todos los viajeros en un alquiler.
     * @param alquilerId ID del alquiler
     * @return Lista de DNIs o lista vacía si hay error
     */
    public List<String> findDnisViajerosEnAlquiler(int alquilerId) {
        try {
            return jdbcTemplate.queryForList(Objects.requireNonNull(sqlViajeroFindByAlquiler, "SQL query 'sql.viajero.findByAlquiler' no configurada"), String.class, alquilerId);
        } catch (DataAccessException e) {
            System.err.println("Error al obtener viajeros del alquiler: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Verifica si un socio es viajero en un alquiler específico.
     * @param dni DNI del socio
     * @param alquilerId ID del alquiler
     * @return true si existe, false si no existe o hay error
     */
    public boolean existeViajero(String dni, int alquilerId) {
        try {
            Integer count = jdbcTemplate.queryForObject(Objects.requireNonNull(sqlViajeroExists, "SQL query 'sql.viajero.exists' no configurada"), Integer.class, dni, alquilerId);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            System.err.println("Error al verificar existencia de viajero: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cuenta cuántos viajeros hay en un alquiler.
     * @param alquilerId ID del alquiler
     * @return Número de viajeros o 0 si hay error
     */
    public int countViajerosEnAlquiler(int alquilerId) {
        try {
            Integer count = jdbcTemplate.queryForObject(Objects.requireNonNull(sqlViajeroCountByAlquiler, "SQL query 'sql.viajero.countByAlquiler' no configurada"), Integer.class, alquilerId);
            return count != null ? count : 0;
        } catch (DataAccessException e) {
            System.err.println("Error al contar viajeros del alquiler: " + e.getMessage());
            return 0;
        }
    }

    /**
     * RowMapper para convertir filas del ResultSet a objetos Alquiler.
     */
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
}
