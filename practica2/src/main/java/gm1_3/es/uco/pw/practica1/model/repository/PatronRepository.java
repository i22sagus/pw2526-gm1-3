// ================================================================================
// ARCHIVO: PatronRepository.java
// PROPOSITO: Repositorio que gestiona todas las operaciones CRUD de patrones
// FUNCIONALIDAD: Acceso a base de datos con control de errores y consultas externalizadas
// ================================================================================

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

import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;

/**
 * Repositorio para gestionar operaciones CRUD de patrones.
 * Las consultas SQL se leen desde el fichero sql.properties.
 */
@Repository
@PropertySource("classpath:sql.properties")
public class PatronRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${sql.patron.findAll}")
    private String sqlFindAll;

    @Value("${sql.patron.findByDni}")
    private String sqlFindByDni;

    @Value("${sql.patron.existsByDni}")
    private String sqlExistsByDni;

    @Value("${sql.patron.findByTipo}")
    private String sqlFindByTipo;

    @Value("${sql.patron.findAvailable}")
    private String sqlFindAvailable;

    @Value("${sql.patron.findAllAvailable}")
    private String sqlFindAllAvailable;

    @Value("${sql.patron.insert}")
    private String sqlInsert;

    @Value("${sql.patron.insertSocio}")
    private String sqlInsertSocio;

    @Value("${sql.patron.update}")
    private String sqlUpdate;

    @Value("${sql.patron.delete}")
    private String sqlDelete;

    /**
     * Inserta un nuevo patrón en la base de datos.
     * @param patron Objeto Patron con los datos a insertar
     * @return número de filas afectadas por la inserción
     */
    public int addPatron(Patron patron) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlInsert, "SQL query 'sql.patron.insert' no configurada"),
                    patron.getDniPatron(),
                    patron.getNombre(),
                    patron.getApellidos(),
                    patron.getFechaNacimiento(),
                    patron.getFechaTitulo(),
                    patron.getTipo());
        } catch (DataAccessException e) {
            System.err.println("Error al insertar patrón: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Crea un nuevo patrón a partir de los datos de un socio.
     * @param socio Objeto Socio con los datos para crear el patrón
     * @return número de filas afectadas por la inserción
     */
    public int createPatronSocio(Socio socio) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlInsertSocio, "SQL query 'sql.patron.insertSocio' no configurada"),
                    socio.getDni(),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getFechaNacimiento(),
                    java.time.LocalDate.now());
        } catch (DataAccessException e) {
            System.err.println("Error al crear patrón desde socio: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Obtiene todos los patrones registrados en la base de datos.
     * @return Lista con todos los patrones o lista vacía si hay error
     */
    public List<Patron> findAll() {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindAll, "SQL query 'sql.patron.findAll' no configurada"), new PatronRowMapper());
        } catch (DataAccessException e) {
            System.err.println("Error al obtener todos los patrones: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Busca un patrón por su DNI.
     * @param dniPatron DNI del patrón a buscar
     * @return Objeto Patron si existe, null si no existe o hay error
     */
    public Patron findByDni(String dniPatron) {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindByDni, "SQL query 'sql.patron.findByDni' no configurada"), new PatronRowMapper(), dniPatron);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró Patrón con dni_patron = " + dniPatron);
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar patrón por DNI: " + e.getMessage());
            return null;
        }
    }

    /**
     * Busca un patrón por su DNI (alias del método findByDni).
     * @param dniPatron DNI del patrón a buscar
     * @return Objeto Patron si existe, null si no existe
     */
    public Patron findByDniPatron(String dniPatron) {
        return findByDni(dniPatron);
    }

    /**
     * Verifica si existe un patrón con un DNI específico.
     * @param dni DNI del patrón a verificar
     * @return true si existe, false si no existe o hay error
     */
    public boolean existsPatronByDni(String dni) {
        try {
            Integer count = jdbcTemplate.queryForObject(Objects.requireNonNull(sqlExistsByDni, "SQL query 'sql.patron.existsByDni' no configurada"), Integer.class, dni);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            System.err.println("Error al verificar existencia de patrón: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene todos los patrones de un tipo específico.
     * @param tipo Tipo de patrón a buscar (empleado o socio)
     * @return Lista de patrones del tipo especificado o lista vacía si hay error
     */
    public List<Patron> findPatronesByTipo(String tipo) {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindByTipo, "SQL query 'sql.patron.findByTipo' no configurada"), new PatronRowMapper(), tipo);
        } catch (DataAccessException e) {
            System.err.println("Error al buscar patrones por tipo: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Obtiene un patrón disponible (sin embarcación asignada).
     * @return Objeto Patron si existe, null si no hay patrones disponibles o hay error
     */
    public Patron findAvailablePatron() {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindAvailable, "SQL query 'sql.patron.findAvailable' no configurada"), new PatronRowMapper());
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar patrón disponible: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene todos los patrones disponibles (sin embarcación asignada).
     * @return Lista de patrones disponibles o lista vacía si hay error
     */
    public List<Patron> findAvailablePatrones() {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindAllAvailable, "SQL query 'sql.patron.findAllAvailable' no configurada"), new PatronRowMapper());
        } catch (DataAccessException e) {
            System.err.println("Error al buscar patrones disponibles: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Actualiza los datos de un patrón existente.
     * @param patron Objeto Patron con los datos actualizados
     * @return número de filas afectadas por la actualización
     */
    public int updatePatron(Patron patron) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlUpdate, "SQL query 'sql.patron.update' no configurada"),
                    patron.getNombre(),
                    patron.getApellidos(),
                    patron.getFechaNacimiento(),
                    patron.getFechaTitulo(),
                    patron.getTipo(),
                    patron.getDniPatron());
        } catch (DataAccessException e) {
            System.err.println("Error al actualizar patrón: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Elimina un patrón de la base de datos.
     * @param dniPatron DNI del patrón a eliminar
     * @return número de filas afectadas por la eliminación
     */
    public int deletePatron(String dniPatron) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlDelete, "SQL query 'sql.patron.delete' no configurada"), dniPatron);
        } catch (DataAccessException e) {
            System.err.println("Error al eliminar patrón: " + e.getMessage());
            return 0;
        }
    }

    /**
     * RowMapper para convertir filas del ResultSet a objetos Patron.
     */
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
