// ================================================================================
// ARCHIVO: PatronRepository.java
// PROPÓSITO: Repositorio que gestiona todas las operaciones CRUD de patrones
// FUNCIONALIDAD: Acceso a base de datos para crear, leer, actualizar y borrar patrones
//                Proporciona consultas especializadas para buscar patrones disponibles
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
import org.springframework.stereotype.Repository;
import org.springframework.lang.NonNull;

// Importaciones de clases de dominio
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;

// Anotación que marca esta clase como repositorio Spring
@Repository
public class PatronRepository {

    // JdbcTemplate inyectado por Spring para ejecutar queries SQL
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Método que inserta un nuevo patrón en la base de datos
     * @param patron Objeto Patron con los datos a insertar
     * @return número de filas afectadas por la inserción
     */
    public int addPatron(Patron patron) {
        // SQL para insertar un nuevo patrón en la tabla PATRON
        String sql = "INSERT INTO PATRON (dni_patron, nombre, apellidos, fecha_nacimiento, fecha_titulo, tipo) VALUES (?, ?, ?, ?, ?, ?)";
        // Ejecuta la inserción y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql,
                patron.getDniPatron(),  // Primer parámetro: DNI del patrón
                patron.getNombre(),      // Segundo parámetro: nombre
                patron.getApellidos(),   // Tercer parámetro: apellidos
                patron.getFechaNacimiento(),  // Cuarto parámetro: fecha de nacimiento
                patron.getFechaTitulo(), // Quinto parámetro: fecha de expedición del título
                patron.getTipo());       // Sexto parámetro: tipo de patrón (empleado o socio)
    }

    /**
     * Método que crea un nuevo patrón a partir de los datos de un socio
     * Se utiliza cuando un socio obtiene el título de patrón
     * @param socio Objeto Socio con los datos para crear el patrón
     * @return número de filas afectadas por la inserción
     */
    public int createPatronSocio(Socio socio) {
        // SQL para insertar un patrón con tipo 'socio'
        String sql = "INSERT INTO PATRON (dni_patron, nombre, apellidos, fecha_nacimiento, fecha_titulo, tipo) VALUES (?, ?, ?, ?, ?, 'socio')";
        // Ejecuta la inserción y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql,
                socio.getDni(),  // DNI del socio que se convierte en patrón
                socio.getNombre(),  // Nombre del socio
                socio.getApellidos(),  // Apellidos del socio
                socio.getFechaNacimiento(),  // Fecha de nacimiento del socio
                java.time.LocalDate.now());  // Fecha actual como fecha de expedición del título
    }

    /**
     * Método que obtiene todos los patrones registrados en la base de datos
     * @return Lista con todos los patrones
     */
    public List<Patron> findAll() {
        // SQL para obtener todos los patrones
        String sql = "SELECT * FROM PATRON";
        // Ejecuta la consulta y mapea los resultados a objetos Patron
        return jdbcTemplate.query(sql, new PatronRowMapper());
    }

    /**
     * Método que busca un patrón por su DNI
     * @param dniPatron DNI del patrón a buscar
     * @return Objeto Patron si existe, null si no existe
     */
    public Patron findByDni(String dniPatron) {
        // SQL para buscar un patrón por su DNI
        String sql = "SELECT * FROM PATRON WHERE dni_patron = ?";
        try {
            // Ejecuta la consulta y mapea el resultado a un objeto Patron
            return jdbcTemplate.queryForObject(sql, new PatronRowMapper(), dniPatron);
        } catch (EmptyResultDataAccessException e) {
            // Si no encuentra el patrón, imprime un mensaje y devuelve null
            System.out.println("No se encontró Patrón con dni_patron = " + dniPatron);
            return null;
        } catch (DataAccessException e) {
            // Si ocurre algún error de acceso a datos, imprime el error
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Método que busca un patrón por su DNI (alias del método findByDni)
     * @param dniPatron DNI del patrón a buscar
     * @return Objeto Patron si existe, null si no existe
     */
    public Patron findByDniPatron(String dniPatron) {
        // Llama al método findByDni con el mismo DNI
        return findByDni(dniPatron);
    }

    /**
     * Método que verifica si existe un patrón con un DNI específico
     * @param dni DNI del patrón a verificar
     * @return true si existe, false si no existe
     */
    public boolean existsPatronByDni(String dni) {
        // SQL para contar cuántos patrones hay con ese DNI
        String sql = "SELECT COUNT(*) FROM PATRON WHERE dni_patron = ?";
        // Ejecuta la consulta y obtiene el contador
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, dni);
        // Devuelve true si el contador es mayor que 0
        return count != null && count > 0;
    }

    /**
     * Método que obtiene todos los patrones de un tipo específico
     * @param tipo Tipo de patrón a buscar (empleado o socio)
     * @return Lista de patrones del tipo especificado
     */
    public List<Patron> findPatronesByTipo(String tipo) {
        // SQL para obtener patrones de un tipo específico
        String sql = "SELECT * FROM PATRON WHERE tipo = ?";
        try {
            // Ejecuta la consulta y mapea los resultados
            return jdbcTemplate.query(sql, new PatronRowMapper(), tipo);
        } catch (DataAccessException e) {
            // Si ocurre un error, imprime el error y devuelve lista vacía
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Método que obtiene un patrón disponible (sin embarcación asignada)
     * Busca el primero de tipo 'empleado' que no esté asignado a ninguna embarcación
     * @return Objeto Patron si existe, null si no hay patrones disponibles
     */
    public Patron findAvailablePatron() {
        // SQL que busca un patrón de tipo 'empleado' que no esté asignado a ninguna embarcación
        String sql = "SELECT p.* FROM PATRON p " +
                     "WHERE p.tipo = 'empleado' " +
                     "AND p.dni_patron NOT IN (SELECT patron_id FROM EMBARCACION WHERE patron_id IS NOT NULL) " +
                     "LIMIT 1";
        try {
            // Ejecuta la consulta y devuelve el primer resultado
            return jdbcTemplate.queryForObject(sql, new PatronRowMapper());
        } catch (EmptyResultDataAccessException e) {
            // Si no hay patrones disponibles, devuelve null
            return null;
        } catch (DataAccessException e) {
            // Si ocurre algún error, imprime el error y devuelve null
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Método que obtiene todos los patrones disponibles (sin embarcación asignada)
     * Busca todos los patrones de tipo 'empleado' que no estén asignados a ninguna embarcación
     * @return Lista de patrones disponibles
     */
    public List<Patron> findAvailablePatrones() {
        // SQL que busca todos los patrones de tipo 'empleado' sin embarcación asignada
        String sql = "SELECT p.* FROM PATRON p " +
                     "WHERE p.tipo = 'empleado' " +
                     "AND p.dni_patron NOT IN (SELECT patron_id FROM EMBARCACION WHERE patron_id IS NOT NULL)";
        try {
            // Ejecuta la consulta y mapea los resultados a una lista
            return jdbcTemplate.query(sql, new PatronRowMapper());
        } catch (DataAccessException e) {
            // Si ocurre un error, imprime el error y devuelve lista vacía
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Método que actualiza los datos de un patrón existente
     * @param patron Objeto Patron con los datos actualizados
     * @return número de filas afectadas por la actualización
     */
    public int updatePatron(Patron patron) {
        // SQL para actualizar los datos de un patrón
        String sql = "UPDATE PATRON SET nombre = ?, apellidos = ?, fecha_nacimiento = ?, fecha_titulo = ?, tipo = ? WHERE dni_patron = ?";
        // Ejecuta la actualización y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql,
                patron.getNombre(),      // Nuevo nombre
                patron.getApellidos(),   // Nuevos apellidos
                patron.getFechaNacimiento(),  // Nueva fecha de nacimiento
                patron.getFechaTitulo(), // Nueva fecha de expedición
                patron.getTipo(),        // Nuevo tipo
                patron.getDniPatron());  // DNI para identificar qué registro actualizar
    }

    /**
     * Método que elimina un patrón de la base de datos
     * @param dniPatron DNI del patrón a eliminar
     * @return número de filas afectadas por la eliminación
     */
    public int deletePatron(String dniPatron) {
        // SQL para eliminar un patrón por su DNI
        String sql = "DELETE FROM PATRON WHERE dni_patron = ?";
        // Ejecuta la eliminación y devuelve el número de filas afectadas
        return jdbcTemplate.update(sql, dniPatron);
    }

    /**
     * Clase interna que implementa RowMapper para convertir filas SQL a objetos Patron
     * Se utiliza para mapear automáticamente los resultados de las queries
     */
    private static class PatronRowMapper implements RowMapper<Patron> {
        @Override
        public Patron mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            // Crea un nuevo objeto Patron vacío
            Patron patron = new Patron();
            // Mapea el DNI del ResultSet al objeto Patron
            patron.setDniPatron(rs.getString("dni_patron"));
            // Mapea el nombre
            patron.setNombre(rs.getString("nombre"));
            // Mapea los apellidos
            patron.setApellidos(rs.getString("apellidos"));
            // Mapea la fecha de nacimiento (si no es null)
            if (rs.getDate("fecha_nacimiento") != null) {
                patron.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
            }
            // Mapea la fecha de expedición del título (si no es null)
            if (rs.getDate("fecha_titulo") != null) {
                patron.setFechaTitulo(rs.getDate("fecha_titulo").toLocalDate());
            }
            // Mapea el tipo de patrón
            patron.setTipo(rs.getString("tipo"));

            // Devuelve el objeto Patron completamente mapeado
            return patron;
        }
    }
}
