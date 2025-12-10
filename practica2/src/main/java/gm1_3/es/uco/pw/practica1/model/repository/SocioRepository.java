/*
 * ================================================================================
 * ARCHIVO: SocioRepository.java
 * PROPOSITO: Repositorio que gestiona las operaciones de base de datos para socios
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

import gm1_3.es.uco.pw.practica1.model.domain.Socio;

/**
 * Repositorio para gestionar operaciones CRUD de socios.
 * Las consultas SQL se leen desde el fichero sql.properties.
 */
@Repository
@PropertySource("classpath:sql.properties")
public class SocioRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Consultas SQL cargadas desde sql.properties
    @Value("${sql.socio.findAll}")
    private String sqlFindAll;

    @Value("${sql.socio.findByDni}")
    private String sqlFindByDni;

    @Value("${sql.socio.findByInscripcion}")
    private String sqlFindByInscripcion;

    @Value("${sql.socio.countByInscripcion}")
    private String sqlCountByInscripcion;

    @Value("${sql.socio.findTitularByInscripcion}")
    private String sqlFindTitularByInscripcion;

    @Value("${sql.socio.insert}")
    private String sqlInsert;

    @Value("${sql.socio.update}")
    private String sqlUpdate;

    @Value("${sql.socio.delete}")
    private String sqlDelete;

    /**
     * Obtiene todos los socios registrados.
     * @return Lista con todos los socios o lista vacía si hay error
     */
    public List<Socio> findAllSocios() {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindAll, "SQL query 'sql.socio.findAll' no configurada"), new SocioRowMapper());
        } catch (DataAccessException e) {
            System.err.println("Error al obtener todos los socios: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Busca un socio específico por su DNI.
     * @param dni DNI del socio a buscar
     * @return Objeto Socio si existe, null si no existe o hay error
     */
    public Socio findSocioByDni(String dni) {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindByDni, "SQL query 'sql.socio.findByDni' no configurada"), new SocioRowMapper(), dni.trim());
        } catch (EmptyResultDataAccessException e) {
            System.out.println("No se encontró socio con dni=" + dni);
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar socio por DNI: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene todos los socios de una inscripción específica.
     * @param inscripcionId ID de la inscripción
     * @return Lista de socios de esa inscripción o lista vacía si hay error
     */
    public List<Socio> findSociosByInscripcion(int inscripcionId) {
        try {
            return jdbcTemplate.query(Objects.requireNonNull(sqlFindByInscripcion, "SQL query 'sql.socio.findByInscripcion' no configurada"), new SocioRowMapper(), inscripcionId);
        } catch (DataAccessException e) {
            System.err.println("Error al buscar socios por inscripción: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Obtiene el primer socio de una inscripción específica.
     * @param inscripcionId ID de la inscripción
     * @return Objeto Socio de esa inscripción, null si no existe o hay error
     */
    public Socio findSocioByInscripcionId(int inscripcionId) {
        try {
            List<Socio> socios = findSociosByInscripcion(inscripcionId);
            return socios.isEmpty() ? null : socios.get(0);
        } catch (Exception e) {
            System.err.println("Error al buscar socio por inscripción ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Cuenta cuántos socios pertenecen a una inscripción específica.
     * @param inscripcionId ID de la inscripción
     * @return Número de socios en esa inscripción o 0 si hay error
     */
    public int countSociosByInscripcion(int inscripcionId) {
        try {
            Integer count = jdbcTemplate.queryForObject(Objects.requireNonNull(sqlCountByInscripcion, "SQL query 'sql.socio.countByInscripcion' no configurada"), Integer.class, inscripcionId);
            return count != null ? count : 0;
        } catch (DataAccessException e) {
            System.err.println("Error al contar socios por inscripción: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Obtiene el socio titular de una inscripción.
     * @param inscripcionId ID de la inscripción
     * @return Objeto Socio que es titular, null si no existe o hay error
     */
    public Socio findTitularByInscripcion(int inscripcionId) {
        try {
            return jdbcTemplate.queryForObject(Objects.requireNonNull(sqlFindTitularByInscripcion, "SQL query 'sql.socio.findTitularByInscripcion' no configurada"), new SocioRowMapper(), inscripcionId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException e) {
            System.err.println("Error al buscar titular por inscripción: " + e.getMessage());
            return null;
        }
    }

    /**
     * Inserta un nuevo socio en la base de datos.
     * @param socio Objeto Socio con los datos a insertar
     * @return número de filas afectadas por la inserción
     */
    public int addSocio(Socio socio) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlInsert, "SQL query 'sql.socio.insert' no configurada"),
                    socio.getDni(),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getFechaNacimiento(),
                    socio.getDireccion(),
                    socio.getFechaAlta(),
                    socio.isTituloPatron(),
                    socio.isEsTitular(),
                    socio.getInscripcionId());
        } catch (DataAccessException e) {
            System.err.println("Error al insertar socio: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Actualiza los datos de un socio existente.
     * @param socio Objeto Socio con los datos actualizados
     * @return número de filas afectadas por la actualización
     */
    public int updateSocio(Socio socio) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlUpdate, "SQL query 'sql.socio.update' no configurada"),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getFechaNacimiento(),
                    socio.getDireccion(),
                    socio.getFechaAlta(),
                    socio.isTituloPatron(),
                    socio.isEsTitular(),
                    socio.getInscripcionId(),
                    socio.getDni());
        } catch (DataAccessException e) {
            System.err.println("Error al actualizar socio: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Elimina un socio de la base de datos.
     * @param dni DNI del socio a eliminar
     * @return número de filas afectadas por la eliminación
     */
    public int deleteSocio(String dni) {
        try {
            return jdbcTemplate.update(Objects.requireNonNull(sqlDelete, "SQL query 'sql.socio.delete' no configurada"), dni);
        } catch (DataAccessException e) {
            System.err.println("Error al eliminar socio: " + e.getMessage());
            return 0;
        }
    }

    /**
     * RowMapper para convertir filas del ResultSet a objetos Socio.
     */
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
