/*
 * ================================================================================
 * ARCHIVO: EmbarcacionAlquilerReservaRepository.java
 * PROPÓSITO: Repositorio que gestiona las operaciones de base de datos para
 *            embarcaciones, alquileres y reservas.
 * FUNCIONALIDAD: Implementa métodos CRUD (Create, Read, Update, Delete) para
 *                embarcaciones, alquileres, reservas y viajeros usando JDBC.
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.model.repository;

// Importación de clases para manejar resultados de bases de datos
import java.sql.ResultSet;
import java.sql.SQLException;
// Importación de List para retornar colecciones
import java.util.List;

// Importaciones de clases de dominio
import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Reserva;
import gm1_3.es.uco.pw.practica1.model.domain.Viajan;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;

// Importación de anotaciones de Spring
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.lang.NonNull;


// Anotación que indica que esta clase es un repositorio (acceso a datos)
@Repository
public class EmbarcacionAlquilerReservaRepository {

    // Inyección de JdbcTemplate para ejecutar operaciones SQL
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Método: findAllEmbarcaciones
     * Propósito: Obtener todas las embarcaciones de la base de datos.
     * Retorno: Lista de todas las embarcaciones registradas
     */
    public List<Embarcacion> findAllEmbarcaciones() {
        // Define la sentencia SQL para obtener todas las embarcaciones
        String sql = "SELECT * FROM EMBARCACION";
        // Ejecuta la consulta y retorna una lista de embarcaciones usando el RowMapper
        return jdbcTemplate.query(sql, new EmbarcacionRowMapper());
    }

    /**
     * Método: findEmbarcacionByMatricula
     * Propósito: Buscar una embarcación específica por su matrícula.
     * Parámetro: matricula - matrícula de la embarcación a buscar
     * Retorno: Embarcacion encontrada o null si no existe
     */
    public Embarcacion findEmbarcacionByMatricula(String matricula) {
        // Define la sentencia SQL para buscar una embarcación por matrícula
        String sql = "SELECT * FROM EMBARCACION WHERE matricula = ?";
        try {
            // Ejecuta la consulta con el parámetro matrícula
            return jdbcTemplate.queryForObject(sql, new EmbarcacionRowMapper(), matricula);
        } catch (EmptyResultDataAccessException e) {
            // Si no se encuentra la embarcación, imprime un mensaje
            System.out.println("No se encontró embarcación con matrícula = " + matricula);
            // Retorna null indicando que no existe
            return null;
        }
    }

    /**
     * Método: findEmbarcacionByPatron
     * Propósito: Buscar una embarcación específica por el DNI del patrón.
     * Parámetro: dniPatron - DNI del patrón cuya embarcación se busca
     * Retorno: Embarcacion asociada al patrón o null si no existe
     */
    public Embarcacion findEmbarcacionByPatron(String dniPatron) {
        // Define la sentencia SQL para buscar una embarcación por patrón
        String sql = "SELECT * FROM EMBARCACION WHERE patron_id = ?";
        try {
            // Ejecuta la consulta con el parámetro DNI del patrón
            return jdbcTemplate.queryForObject(sql, new EmbarcacionRowMapper(), dniPatron);
        } catch (EmptyResultDataAccessException e) {
            // Si no existe embarcación con ese patrón, retorna null
            return null;
        }
    }

    /**
     * Método: addEmbarcacion
     * Propósito: Insertar una nueva embarcación en la base de datos.
     * Parámetro: embarcacion - objeto Embarcacion con los datos a insertar
     * Retorno: Número de filas insertadas (1 si tuvo éxito, 0 si no)
     */
    public int addEmbarcacion(Embarcacion embarcacion) {
        // Define la sentencia SQL para insertar una nueva embarcación
        String sql = "INSERT INTO EMBARCACION (matricula, tipo, nombre, plazas, eslora, manga, calado, patron_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        // Ejecuta la actualización con los parámetros del objeto Embarcacion
        return jdbcTemplate.update(sql,
                embarcacion.getMatricula(),      // Parámetro 1: matrícula
                embarcacion.getTipo(),            // Parámetro 2: tipo
                embarcacion.getNombre(),          // Parámetro 3: nombre
                embarcacion.getPlazas(),          // Parámetro 4: plazas
                embarcacion.getEslora(),          // Parámetro 5: eslora
                embarcacion.getManga(),           // Parámetro 6: manga
                embarcacion.getCalado(),          // Parámetro 7: calado
                embarcacion.getPatronId());       // Parámetro 8: patron_id
    }

    /**
     * Método: updateEmbarcacion
     * Propósito: Actualizar una embarcación existente en la base de datos.
     * Parámetro: embarcacion - objeto Embarcacion con los datos actualizados
     * Retorno: Número de filas actualizadas (1 si tuvo éxito, 0 si no)
     */
    public int updateEmbarcacion(Embarcacion embarcacion) {
        // Define la sentencia SQL para actualizar una embarcacion existente
        String sql = "UPDATE EMBARCACION SET tipo = ?, nombre = ?, plazas = ?, eslora = ?, manga = ?, calado = ?, patron_id = ? WHERE matricula = ?";
        // Ejecuta la actualización con los parámetros del objeto Embarcacion
        return jdbcTemplate.update(sql,
                embarcacion.getTipo(),            // Parámetro 1: tipo
                embarcacion.getNombre(),          // Parámetro 2: nombre
                embarcacion.getPlazas(),          // Parámetro 3: plazas
                embarcacion.getEslora(),          // Parámetro 4: eslora
                embarcacion.getManga(),           // Parámetro 5: manga
                embarcacion.getCalado(),          // Parámetro 6: calado
                embarcacion.getPatronId(),        // Parámetro 7: patron_id
                embarcacion.getMatricula());      // Parámetro 8: WHERE matricula (criterio de búsqueda)
    }

    /**
     * Método: updatePatronEmbarcacion
     * Propósito: Actualizar solo el patrón de una embarcación.
     * Parámetros: matricula - matrícula de la embarcación, patronId - nuevo patrón
     * Retorno: Número de filas actualizadas
     */
    public int updatePatronEmbarcacion(String matricula, String patronId) {
        // Define la sentencia SQL para actualizar solo el patrón
        String sql = "UPDATE EMBARCACION SET patron_id = ? WHERE matricula = ?";
        // Ejecuta la actualización con los parámetros
        return jdbcTemplate.update(sql, patronId, matricula);
    }

    /**
     * Método: deleteEmbarcacion
     * Propósito: Eliminar una embarcación de la base de datos.
     * Parámetro: matricula - matrícula de la embarcación a eliminar
     * Retorno: Número de filas eliminadas (1 si tuvo éxito, 0 si no)
     */
    public int deleteEmbarcacion(String matricula) {
        // Define la sentencia SQL para eliminar una embarcación
        String sql = "DELETE FROM Embarcacion WHERE matricula = ?";
        // Ejecuta la eliminación con el parámetro matrícula
        return jdbcTemplate.update(sql, matricula);
    }

    // ... métodos para Alquiler, Reserva, Viajan ... (por limitación de tamaño)
    
    /**
     * Método: findAllAlquileres
     * Propósito: Obtener todos los alquileres de la base de datos.
     * Retorno: Lista de todos los alquileres registrados
     */
    public List<Alquiler> findAllAlquileres() {
        String sql = "SELECT * FROM ALQUILER";
        return jdbcTemplate.query(sql, new AlquilerRowMapper());
    }

    /**
     * Método: findAlquilerById
     * Propósito: Buscar un alquiler específico por su ID.
     * Parámetro: id - ID del alquiler a buscar
     * Retorno: Alquiler encontrado o null si no existe
     */
    public Alquiler findAlquilerById(int id) {
        String sql = "SELECT * FROM ALQUILER WHERE alquiler_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new AlquilerRowMapper(), id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /**
     * Método: addAlquiler
     * Propósito: Insertar un nuevo alquiler en la base de datos.
     * Parámetro: alquiler - objeto Alquiler con los datos a insertar
     * Retorno: Número de filas insertadas
     */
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

    /**
     * Método: updateAlquiler
     * Propósito: Actualizar un alquiler existente.
     * Parámetro: alquiler - objeto Alquiler con los datos actualizados
     * Retorno: Número de filas actualizadas
     */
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

    /**
     * Método: deleteAlquiler
     * Propósito: Eliminar un alquiler de la base de datos.
     * Parámetro: id - ID del alquiler a eliminar
     * Retorno: Número de filas eliminadas
     */
    public int deleteAlquiler(int id) {
        String sql = "DELETE FROM ALQUILER WHERE alquiler_id = ?";
        return jdbcTemplate.update(sql, id);
    }

    /**
     * Método: findAllReservas
     * Propósito: Obtener todas las reservas de la base de datos.
     * Retorno: Lista de todas las reservas registradas
     */
    public List<Reserva> findAllReservas() {
        String sql = "SELECT * FROM RESERVA";
        return jdbcTemplate.query(sql, new ReservaRowMapper());
    }

    /**
     * Método: findReservaById
     * Propósito: Buscar una reserva específica por su ID.
     * Parámetro: id - ID de la reserva a buscar
     * Retorno: Reserva encontrada o null si no existe
     */
    public Reserva findReservaById(int id) {
        String sql = "SELECT * FROM RESERVA WHERE reserva_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new ReservaRowMapper(), id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /**
     * Método: addReserva
     * Propósito: Insertar una nueva reserva en la base de datos.
     * Parámetro: reserva - objeto Reserva con los datos a insertar
     * Retorno: Número de filas insertadas
     */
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

    /**
     * Método: updateReserva
     * Propósito: Actualizar una reserva existente.
     * Parámetro: reserva - objeto Reserva con los datos actualizados
     * Retorno: Número de filas actualizadas
     */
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

    /**
     * Método: deleteReserva
     * Propósito: Eliminar una reserva de la base de datos.
     * Parámetro: id - ID de la reserva a eliminar
     * Retorno: Número de filas eliminadas
     */
    public int deleteReserva(int id) {
        String sql = "DELETE FROM RESERVA WHERE reserva_id = ?";
        return jdbcTemplate.update(sql, id);
    }

    /**
     * Método: addViajero
     * Propósito: Añadir un viajero (socio) a un alquiler.
     * Parámetros: dni - DNI del socio, alquilerId - ID del alquiler
     * Retorno: Número de filas insertadas
     */
    public int addViajero(String dni, int alquilerId) {
        String sql = "INSERT INTO VIAJAN (dni, alquiler_id) VALUES (?, ?)";
        return jdbcTemplate.update(sql, dni, alquilerId);
    }

    /**
     * Método: removeViajero
     * Propósito: Eliminar un viajero de un alquiler.
     * Parámetros: dni - DNI del socio, alquilerId - ID del alquiler
     * Retorno: Número de filas eliminadas
     */
    public int removeViajero(String dni, int alquilerId) {
        String sql = "DELETE FROM VIAJAN WHERE dni = ? AND alquiler_id = ?";
        return jdbcTemplate.update(sql, dni, alquilerId);
    }

    /**
     * Método: findDnisViajerosEnAlquiler
     * Propósito: Obtener los DNIs de todos los viajeros en un alquiler.
     * Parámetro: alquilerId - ID del alquiler
     * Retorno: Lista de DNIs de los viajeros
     */
    public List<String> findDnisViajerosEnAlquiler(int alquilerId) {
        String sql = "SELECT dni FROM VIAJAN WHERE alquiler_id = ?";
        return jdbcTemplate.queryForList(sql, String.class, alquilerId);
    }

    /**
     * Método: existeViajero
     * Propósito: Verificar si un socio es viajero en un alquiler específico.
     * Parámetros: dni - DNI del socio, alquilerId - ID del alquiler
     * Retorno: true si existe, false si no existe
     */
    public boolean existeViajero(String dni, int alquilerId) {
        String sql = "SELECT COUNT(*) FROM VIAJAN WHERE dni = ? AND alquiler_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, dni, alquilerId);
        return count != null && count > 0;
    }

    /**
     * Método: countViajerosEnAlquiler
     * Propósito: Contar cuántos viajeros hay en un alquiler.
     * Parámetro: alquilerId - ID del alquiler
     * Retorno: Número de viajeros en el alquiler
     */
    public int countViajerosEnAlquiler(int alquilerId) {
        String sql = "SELECT COUNT(*) FROM VIAJAN WHERE alquiler_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, alquilerId);
        return count != null ? count : 0;
    }

    /**
     * Clase interna: EmbarcacionRowMapper
     * Propósito: Mapear filas del ResultSet a objetos Embarcacion
     * Funcionalidad: Convierte los resultados de SQL en objetos Java
     */
    private static class EmbarcacionRowMapper implements RowMapper<Embarcacion> {
        // Implementa el método mapRow que convierte cada fila en un objeto Embarcacion
        @Override
        public Embarcacion mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            // Crea un nuevo objeto Embarcacion
            Embarcacion e = new Embarcacion();
            // Extrae el valor de matrícula de la fila actual
            e.setMatricula(rs.getString("matricula"));
            // Extrae el valor de tipo de la fila actual
            e.setTipo(rs.getString("tipo"));
            // Extrae el valor de nombre de la fila actual
            e.setNombre(rs.getString("nombre"));
            // Extrae el valor de plazas de la fila actual
            e.setPlazas(rs.getInt("plazas"));
            // Extrae el valor de eslora de la fila actual
            e.setEslora(rs.getFloat("eslora"));
            // Extrae el valor de manga de la fila actual
            e.setManga(rs.getFloat("manga"));
            // Extrae el valor de calado de la fila actual
            e.setCalado(rs.getFloat("calado"));
            // Extrae el valor de patron_id de la fila actual
            e.setPatronId(rs.getString("patron_id"));
            // Retorna el objeto Embarcacion completamente inicializado
            return e;
        }
    }

    /**
     * Clase interna: AlquilerRowMapper
     * Propósito: Mapear filas del ResultSet a objetos Alquiler
     * Funcionalidad: Convierte los resultados de SQL en objetos Java
     */
    private static class AlquilerRowMapper implements RowMapper<Alquiler> {
        // Implementa el método mapRow que convierte cada fila en un objeto Alquiler
        @Override
        public Alquiler mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            // Crea un nuevo objeto Alquiler
            Alquiler a = new Alquiler();
            // Extrae el ID del alquiler de la fila actual
            a.setAlquilerId(rs.getInt("alquiler_id"));
            // Extrae el ID de inscripción de la fila actual
            a.setInscripcionId(rs.getInt("inscripcion_id"));
            // Extrae la matrícula de la fila actual
            a.setMatricula(rs.getString("matricula"));
            // Verifica y extrae la fecha de inicio (puede ser null)
            if (rs.getDate("fecha_inicio") != null)
                a.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
            // Verifica y extrae la fecha de fin (puede ser null)
            if (rs.getDate("fecha_fin") != null)
                a.setFechaFin(rs.getDate("fecha_fin").toLocalDate());
            // Extrae el número de plazas de la fila actual
            a.setPlazas(rs.getInt("plazas"));
            // Extrae el precio total de la fila actual
            a.setPrecioTotal(rs.getFloat("precio_total"));
            // Extrae el DNI del patrón original
            String patronOriginal = rs.getString("patron_original_id");
            // Verifica que el patrón original no sea null
            if (patronOriginal != null) {
                // Asigna el patrón original si existe
                a.setPatronOriginalId(patronOriginal);
            }
            // Retorna el objeto Alquiler completamente inicializado
            return a;
        }
    }

    /**
     * Clase interna: ReservaRowMapper
     * Propósito: Mapear filas del ResultSet a objetos Reserva
     * Funcionalidad: Convierte los resultados de SQL en objetos Java
     */
    private static class ReservaRowMapper implements RowMapper<Reserva> {
        // Implementa el método mapRow que convierte cada fila en un objeto Reserva
        @Override
        public Reserva mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            // Crea un nuevo objeto Reserva
            Reserva r = new Reserva();
            // Extrae el ID de la reserva de la fila actual
            r.setReservaId(rs.getInt("reserva_id"));
            // Extrae el DNI del socio de la fila actual
            r.setDni(rs.getString("dni"));
            // Extrae la matrícula de la fila actual
            r.setMatricula(rs.getString("matricula"));
            // Verifica y extrae la fecha (puede ser null)
            if (rs.getDate("fecha") != null)
                r.setFecha(rs.getDate("fecha").toLocalDate());
            // Extrae el número de plazas de la fila actual
            r.setPlazas(rs.getInt("plazas"));
            // Extrae el propósito de la fila actual
            r.setProposito(rs.getString("proposito"));
            // Extrae el precio de la fila actual
            r.setPrecio(rs.getFloat("precio"));
            // Retorna el objeto Reserva completamente inicializado
            return r;
        }
    }
}
