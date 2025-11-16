// ================================================================================
// ARCHIVO: SocioInscripcionRepository.java
// PROPÓSITO: Repositorio que gestiona todas las operaciones CRUD de socios e inscripciones
// FUNCIONALIDAD: Acceso a base de datos para crear, leer, actualizar y borrar socios e inscripciones
//                Proporciona consultas especializadas para manejar relaciones entre socios
// ================================================================================

package gm1_3.es.uco.pw.practica1.model.repository;

// Importaciones para manejo de bases de datos SQL
import java.sql.ResultSet;
import java.sql.SQLException;
// Importaciones para trabajar con listas
import java.util.List;

// Importaciones de Spring Framework para acceso a datos
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

// Importaciones de clases de dominio
import gm1_3.es.uco.pw.practica1.model.domain.Inscripcion;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;

// Anotación que marca esta clase como repositorio Spring
@Repository
public class SocioInscripcionRepository {

    // JdbcTemplate inyectado por Spring para ejecutar queries SQL
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Método que obtiene todas las inscripciones de la base de datos
     * @return Lista con todas las inscripciones
     */
    public List<Inscripcion> findAllInscripciones() {
        // SQL para obtener todas las inscripciones de la tabla INSCRIPCION
        String sql = "SELECT * FROM `INSCRIPCION`";
        // Ejecuta la consulta y mapea los resultados a objetos Inscripcion
        return jdbcTemplate.query(sql, new InscripcionRowMapper());
    }

    /**
     * Método que busca una inscripción específica por su ID
     * @param id ID de la inscripción a buscar
     * @return Objeto Inscripcion si existe, null si no existe
     */
    public Inscripcion findInscripcionById(int id) {
        // SQL para buscar una inscripción por su ID
        String sql = "SELECT * FROM `INSCRIPCION` WHERE `inscripcion_id` = ?";
        try {
            // Ejecuta la consulta y mapea el resultado
            return jdbcTemplate.queryForObject(sql, new InscripcionRowMapper(), id);
        } catch (DataAccessException e) {
            // Si ocurre un error o no existe, devuelve null
            return null;
        }
    }

    /**
     * Método que inserta una nueva inscripción en la base de datos
     * @param inscripcion Objeto Inscripcion con los datos a insertar
     * @return número de filas afectadas por la inserción
     */
    public int addInscripcion(Inscripcion inscripcion) {
        // SQL para insertar una nueva inscripción
        String sql = "INSERT INTO `INSCRIPCION` (`inscripcion_id`, `tipo`, `cuota`, `fecha_creacion`) VALUES (?, ?, ?, ?)";
        // Ejecuta la inserción y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql,
                inscripcion.getInscripcionId(),  // ID de la inscripción
                inscripcion.getTipo(),            // Tipo (individual o familiar)
                inscripcion.getCuota(),          // Cuota a pagar
                inscripcion.getFechaCreacion()); // Fecha de creación
    }

    /**
     * Método que actualiza una inscripción existente
     * @param inscripcion Objeto Inscripcion con los datos actualizados
     * @return número de filas afectadas por la actualización
     */
    public int updateInscripcion(Inscripcion inscripcion) {
        // SQL para actualizar una inscripción existente
        String sql = "UPDATE `INSCRIPCION` SET `tipo` = ?, `cuota` = ?, `fecha_creacion` = ? WHERE `inscripcion_id` = ?";
        // Ejecuta la actualización y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql,
                inscripcion.getTipo(),           // Nuevo tipo
                inscripcion.getCuota(),         // Nueva cuota
                inscripcion.getFechaCreacion(), // Nueva fecha de creación
                inscripcion.getInscripcionId());  // ID para identificar qué registro actualizar
    }

    /**
     * Método que elimina una inscripción de la base de datos
     * @param id ID de la inscripción a eliminar
     * @return número de filas afectadas por la eliminación
     */
    public int deleteInscripcion(int id) {
        // SQL para eliminar una inscripción por su ID
        String sql = "DELETE FROM `INSCRIPCION` WHERE `inscripcion_id` = ?";
        // Ejecuta la eliminación y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql, id);
    }

    /**
     * Método que obtiene todos los socios registrados
     * @return Lista con todos los socios
     */
    public List<Socio> findAllSocios() {
        // SQL para obtener todos los socios de la tabla SOCIO
        String sql = "SELECT * FROM `SOCIO`";
        // Ejecuta la consulta y mapea los resultados a objetos Socio
        return jdbcTemplate.query(sql, new SocioRowMapper());
    }

    /**
     * Método que busca un socio específico por su DNI
     * @param dni DNI del socio a buscar
     * @return Objeto Socio si existe, null si no existe
     */
    public Socio findSocioByDni(String dni) {
        // SQL que busca un socio por DNI usando TRIM y LOWER para búsqueda insensible a mayúsculas/minúsculas
        String sql = "SELECT * FROM SOCIO WHERE TRIM(LOWER(dni)) = LOWER(?)";
        try {
            // Ejecuta la consulta y mapea el resultado
            return jdbcTemplate.queryForObject(sql, new SocioRowMapper(), dni.trim());
        } catch (EmptyResultDataAccessException e) {
            // Si no encuentra el socio, imprime un mensaje
            System.out.println("No se encontró socio con dni=" + dni);
            return null;
        } catch (DataAccessException e) {
            // Si ocurre algún error de acceso a datos
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Método que obtiene todos los socios de una inscripción específica
     * @param inscripcionId ID de la inscripción
     * @return Lista de socios de esa inscripción
     */
    public List<Socio> findSociosByInscripcion(int inscripcionId) {
        // SQL para obtener todos los socios de una inscripción
        String sql = "SELECT * FROM `SOCIO` WHERE `inscripcion_id` = ?";
        // Ejecuta la consulta y mapea los resultados
        return jdbcTemplate.query(sql, new SocioRowMapper(), inscripcionId);
    }

    /**
     * Método que inserta un nuevo socio en la base de datos
     * @param socio Objeto Socio con los datos a insertar
     * @return número de filas afectadas por la inserción
     */
    public int addSocio(Socio socio) {
        // SQL para insertar un nuevo socio en la tabla SOCIO
        String sql = "INSERT INTO `SOCIO` (`dni`, `nombre`, `apellidos`, `fecha_nacimiento`, `direccion`, `fecha_alta`, `titulo_patron`, `es_titular`, `inscripcion_id`) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        // Ejecuta la inserción y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql,
                socio.getDni(),           // DNI del socio
                socio.getNombre(),        // Nombre del socio
                socio.getApellidos(),     // Apellidos del socio
                socio.getFechaNacimiento(),  // Fecha de nacimiento
                socio.getDireccion(),     // Dirección del socio
                socio.getFechaAlta(),     // Fecha de alta en el club
                socio.isTituloPatron(),   // Si tiene título de patrón
                socio.isEsTitular(),      // Si es titular de la inscripción
                socio.getInscripcionId()); // ID de la inscripción a la que pertenece
    }

    /**
     * Método que actualiza los datos de un socio existente
     * @param socio Objeto Socio con los datos actualizados
     * @return número de filas afectadas por la actualización
     */
    public int updateSocio(Socio socio) {
        // SQL para actualizar los datos de un socio existente
        String sql = "UPDATE `SOCIO` SET `nombre` = ?, `apellidos` = ?, `fecha_nacimiento` = ?, `direccion` = ?, " +
                     "`fecha_alta` = ?, `titulo_patron` = ?, `es_titular` = ?, `inscripcion_id` = ? WHERE `dni` = ?";
        // Ejecuta la actualización y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql,
                socio.getNombre(),       // Nuevo nombre
                socio.getApellidos(),    // Nuevos apellidos
                socio.getFechaNacimiento(),  // Nueva fecha de nacimiento
                socio.getDireccion(),    // Nueva dirección
                socio.getFechaAlta(),    // Nueva fecha de alta
                socio.isTituloPatron(),  // Nuevo valor del título de patrón
                socio.isEsTitular(),     // Nuevo valor de si es titular
                socio.getInscripcionId(),  // Nuevo ID de inscripción
                socio.getDni());         // DNI para identificar qué registro actualizar
    }

    /**
     * Método que elimina un socio de la base de datos
     * @param dni DNI del socio a eliminar
     * @return número de filas afectadas por la eliminación
     */
    public int deleteSocio(String dni) {
        // SQL para eliminar un socio por su DNI
        String sql = "DELETE FROM `SOCIO` WHERE `dni` = ?";
        // Ejecuta la eliminación y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql, dni);
    }

    /**
     * Método que cuenta cuántos socios pertenecen a una inscripción específica
     * @param inscripcionId ID de la inscripción
     * @return Número de socios en esa inscripción
     */
    public int countSociosByInscripcion(int inscripcionId) {
        // SQL para contar los socios de una inscripción
        String sql = "SELECT COUNT(*) FROM `SOCIO` WHERE `inscripcion_id` = ?";
        // Ejecuta la consulta y obtiene el contador
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, inscripcionId);
        // Devuelve el contador o 0 si es null
        return count != null ? count : 0;
    }

    /**
     * Método que obtiene el socio titular de una inscripción
     * @param inscripcionId ID de la inscripción
     * @return Objeto Socio que es titular, null si no existe
     */
    public Socio findTitularByInscripcion(int inscripcionId) {
        // SQL para obtener el socio titular de una inscripción
        String sql = "SELECT * FROM `SOCIO` WHERE `inscripcion_id` = ? AND `es_titular` = true";
        try {
            // Ejecuta la consulta y mapea el resultado
            return jdbcTemplate.queryForObject(sql, new SocioRowMapper(), inscripcionId);
        } catch (EmptyResultDataAccessException e) {
            // Si no hay titular, devuelve null
            return null;
        }
    }

    /**
     * Clase interna que implementa RowMapper para convertir filas SQL a objetos Inscripcion
     */
    private static class InscripcionRowMapper implements RowMapper<Inscripcion> {
        @Override
        public Inscripcion mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            // Crea un nuevo objeto Inscripcion vacío
            Inscripcion inscripcion = new Inscripcion();
            // Mapea el ID de la inscripción
            inscripcion.setInscripcionId(rs.getInt("inscripcion_id"));
            // Mapea el tipo de inscripción
            inscripcion.setTipo(rs.getString("tipo"));
            // Mapea la fecha de creación (si no es null)
            if (rs.getDate("fecha_creacion") != null) {
                inscripcion.setFechaCreacion(rs.getDate("fecha_creacion").toLocalDate());
            }
            // Mapea la cuota
            inscripcion.setCuota(rs.getFloat("cuota"));
            // Devuelve el objeto completamente mapeado
            return inscripcion;
        }
    }

    /**
     * Clase interna que implementa RowMapper para convertir filas SQL a objetos Socio
     */
    private static class SocioRowMapper implements RowMapper<Socio> {
        @Override
        public Socio mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            // Crea un nuevo objeto Socio vacío
            Socio socio = new Socio();
            // Mapea el DNI
            socio.setDni(rs.getString("dni"));
            // Mapea el nombre
            socio.setNombre(rs.getString("nombre"));
            // Mapea los apellidos
            socio.setApellidos(rs.getString("apellidos"));
            // Mapea la fecha de nacimiento (si no es null)
            if (rs.getDate("fecha_nacimiento") != null) {
                socio.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
            }
            // Mapea la dirección
            socio.setDireccion(rs.getString("direccion"));
            // Mapea la fecha de alta (si no es null)
            if (rs.getDate("fecha_alta") != null) {
                socio.setFechaAlta(rs.getDate("fecha_alta").toLocalDate());
            }
            // Mapea si tiene título de patrón
            socio.setTituloPatron(rs.getBoolean("titulo_patron"));
            // Mapea si es titular de la inscripción
            socio.setEsTitular(rs.getBoolean("es_titular"));
            // Mapea el ID de la inscripción a la que pertenece
            socio.setInscripcionId(rs.getInt("inscripcion_id"));
            // Devuelve el objeto completamente mapeado
            return socio;
        }
    }
}
