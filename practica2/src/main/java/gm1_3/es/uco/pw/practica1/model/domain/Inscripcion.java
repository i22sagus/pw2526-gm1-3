/*
 * ================================================================================
 * ARCHIVO: Inscripcion.java
 * PROPÓSITO: Clase de dominio que representa una inscripción de socio en el club.
 * FUNCIONALIDAD: Almacena información sobre una inscripción que puede ser
 *                individual (1 socio) o familiar (múltiples socios).
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.model.domain;

// Importación de la clase para manejar fechas sin hora
import java.time.LocalDate;

/**
 * Clase que representa una inscripción de socio en el club náutico.
 * Una inscripción agrupa a uno o más socios bajo una misma cuota anual.
 */
public class Inscripcion {
    // ID único de la inscripción - identificador numérico incrementado
    private int inscripcionId_;
    // Tipo de inscripción - puede ser "individual" (1 socio) o "familiar" (múltiples socios)
    private String tipo_;
    // Cuota anual en euros - precio que deben pagar por la inscripción en un año
    private float cuota_;
    // Fecha de creación de la inscripción - cuándo se creo la inscripción
    private LocalDate fechaCreacion_;
    
    /**
     * Constructor vacío de la clase Inscripcion.
     * Se utiliza para crear instancias sin parámetros iniciales.
     */
    public Inscripcion() {}

    /**
     * Constructor parametrizado de Inscripcion.
     * Inicializa todas las propiedades de la inscripción de una vez.
     * @param inscripcionId ID único de la inscripción
     * @param tipo Tipo de inscripción ("individual" o "familiar")
     * @param cuota Cuota anual en euros
     * @param fechaCreacion Fecha de creación de la inscripción
     */
    public Inscripcion(int inscripcionId, String tipo, float cuota, LocalDate fechaCreacion) {
        // Asigna el ID único de la inscripción
        inscripcionId_ = inscripcionId;
        // Asigna el tipo de inscripción (individual o familiar)
        tipo_ = tipo;
        // Asigna la cuota anual a pagar
        cuota_ = cuota;
        // Asigna la fecha de creación de la inscripción
        fechaCreacion_ = fechaCreacion;
    }

    // Getter para obtener el ID de inscripción
    public int getInscripcionId() { return inscripcionId_; }
    // Setter para modificar el ID de inscripción
    public void setInscripcionId(int inscripcionId) { inscripcionId_ = inscripcionId; }

    // Getter para obtener el tipo de inscripción
    public String getTipo() { return tipo_; }
    // Setter para modificar el tipo de inscripción
    public void setTipo(String tipo) { tipo_ = tipo; }

    // Getter para obtener la cuota anual
    public float getCuota() { return cuota_; }
    /**
     * Setter para modificar la cuota anual con validación.
     * Valida que la cuota no sea negativa antes de asignarla.
     * @param cuota Cuota anual en euros a asignar
     * @throws IllegalArgumentException si la cuota es negativa
     */
    public void setCuota(float cuota) {
        // Valida que la cuota no sea un valor negativo
        if (cuota < 0) {
            // Lanza una excepción si se intenta asignar una cuota negativa
            throw new IllegalArgumentException("La cuota no puede ser negativa.");
        }
        // Asigna la cuota validada
        cuota_ = cuota;
    }

    // Getter para obtener la fecha de creación
    public LocalDate getFechaCreacion() { return fechaCreacion_; }
    // Setter para modificar la fecha de creación
    public void setFechaCreacion(LocalDate fechaCreacion) { fechaCreacion_ = fechaCreacion; }
}
