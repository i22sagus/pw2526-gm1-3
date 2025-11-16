/*
 * ================================================================================
 * ARCHIVO: Alquiler.java
 * PROPÓSITO: Clase de dominio que representa un alquiler de embarcación.
 * FUNCIONALIDAD: Almacena información sobre un alquiler incluyendo la embarcación,
 *                fechas, número de plazas, precio y el patrón original de la embarcación.
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.model.domain;

// Importación de la clase para manejar fechas sin hora
import java.time.LocalDate;

/**
 * Clase que representa un alquiler de embarcación en el sistema.
 * Un alquiler permite que un socio con título de patrón alquile una embarcación
 * por un período determinado con un precio específico.
 */
public class Alquiler {
    // ID único del alquiler - identificador numérico incrementado
    private int alquilerId_;
    // ID de la inscripción del socio que realiza el alquiler - referencia a la inscripción
    private int inscripcionId_;
    // Matrícula de la embarcación alquilada - código único de identificación de la embarcación
    private String matricula_;
    // Fecha de inicio del período de alquiler - cuándo comienza el alquiler
    private LocalDate fechaInicio_;
    // Fecha de fin del período de alquiler - cuándo finaliza el alquiler
    private LocalDate fechaFin_;
    // Número de plazas disponibles en el alquiler - cuántos pasajeros pueden viajar
    private int plazas_;
    // Precio total del alquiler - coste total del alquiler completo
    private float precioTotal_;
    // DNI del patrón original de la embarcación antes del alquiler - para restaurar después
    private String patronOriginalId_;

    /**
     * Constructor vacío de la clase Alquiler.
     * Se utiliza para crear instancias sin parámetros iniciales.
     */
    public Alquiler() {}

    /**
     * Constructor de Alquiler sin el patrón original.
     * Útil cuando no se necesita guardar al patrón original.
     * @param alquilerId ID único del alquiler
     * @param inscripcionId ID de la inscripción del socio
     * @param matricula Matrícula de la embarcación
     * @param fechaInicio Fecha de inicio del alquiler
     * @param fechaFin Fecha de fin del alquiler
     * @param plazas Número de plazas disponibles
     * @param precioTotal Precio total del alquiler
     */
    public Alquiler(int alquilerId, int inscripcionId, String matricula, LocalDate fechaInicio, LocalDate fechaFin, int plazas, float precioTotal) {
        // Asigna el ID único del alquiler
        alquilerId_ = alquilerId;
        // Asigna el ID de inscripción del socio que alquila
        inscripcionId_ = inscripcionId;
        // Asigna la matrícula de la embarcación a alquilar
        matricula_ = matricula;
        // Asigna la fecha de inicio del período de alquiler
        fechaInicio_ = fechaInicio;
        // Asigna la fecha de fin del período de alquiler
        fechaFin_ = fechaFin;
        // Asigna el número de plazas disponibles en el alquiler
        plazas_ = plazas;
        // Asigna el precio total que se pagará por el alquiler
        precioTotal_ = precioTotal;
    }

    /**
     * Constructor de Alquiler con el patrón original.
     * Se utiliza para guardar al patrón original y poder restaurarlo después del alquiler.
     * @param alquilerId ID único del alquiler
     * @param inscripcionId ID de la inscripción del socio
     * @param matricula Matrícula de la embarcación
     * @param fechaInicio Fecha de inicio del alquiler
     * @param fechaFin Fecha de fin del alquiler
     * @param plazas Número de plazas disponibles
     * @param precioTotal Precio total del alquiler
     * @param patronOriginalId DNI del patrón original de la embarcación
     */
    public Alquiler(int alquilerId, int inscripcionId, String matricula, LocalDate fechaInicio, LocalDate fechaFin, int plazas, float precioTotal, String patronOriginalId) {
        // Asigna el ID único del alquiler
        alquilerId_ = alquilerId;
        // Asigna el ID de inscripción del socio que alquila
        inscripcionId_ = inscripcionId;
        // Asigna la matrícula de la embarcación a alquilar
        matricula_ = matricula;
        // Asigna la fecha de inicio del período de alquiler
        fechaInicio_ = fechaInicio;
        // Asigna la fecha de fin del período de alquiler
        fechaFin_ = fechaFin;
        // Asigna el número de plazas disponibles en el alquiler
        plazas_ = plazas;
        // Asigna el precio total que se pagará por el alquiler
        precioTotal_ = precioTotal;
        // Asigna el DNI del patrón original para poder restaurarlo después
        patronOriginalId_ = patronOriginalId;
    }

    // Getter para obtener el ID único del alquiler
    public int getAlquilerId() { return alquilerId_; }
    // Setter para modificar el ID único del alquiler
    public void setAlquilerId(int alquilerId) { alquilerId_ = alquilerId; }

    // Getter para obtener el ID de inscripción del socio
    public int getInscripcionId() { return inscripcionId_; }
    // Setter para modificar el ID de inscripción del socio
    public void setInscripcionId(int inscripcionId) { inscripcionId_ = inscripcionId; }

    // Getter para obtener la matrícula de la embarcación alquilada
    public String getMatricula() { return matricula_; }
    // Setter para modificar la matrícula de la embarcación
    public void setMatricula(String matricula) { matricula_ = matricula; }

    // Getter para obtener la fecha de inicio del alquiler
    public LocalDate getFechaInicio() { return fechaInicio_; }
    // Setter para modificar la fecha de inicio del alquiler
    public void setFechaInicio(LocalDate fechaInicio) { fechaInicio_ = fechaInicio; }

    // Getter para obtener la fecha de fin del alquiler
    public LocalDate getFechaFin() { return fechaFin_; }
    // Setter para modificar la fecha de fin del alquiler
    public void setFechaFin(LocalDate fechaFin) { fechaFin_ = fechaFin; }

    // Getter para obtener el número de plazas disponibles
    public int getPlazas() { return plazas_; }
    // Setter para modificar el número de plazas disponibles
    public void setPlazas(int plazas) { plazas_ = plazas; }

    // Getter para obtener el precio total del alquiler
    public float getPrecioTotal() { return precioTotal_; }
    // Setter para modificar el precio total del alquiler
    public void setPrecioTotal(float precioTotal) { precioTotal_ = precioTotal; }

    // Getter para obtener el DNI del patrón original de la embarcación
    public String getPatronOriginalId() { return patronOriginalId_; }
    // Setter para modificar el DNI del patrón original
    public void setPatronOriginalId(String patronOriginalId) { patronOriginalId_ = patronOriginalId; }
}
