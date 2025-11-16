/*
 * ================================================================================
 * ARCHIVO: Reserva.java
 * PROPÓSITO: Clase de dominio que representa una reserva de actividad.
 * FUNCIONALIDAD: Almacena información sobre una reserva de una embarcación
 *                para una actividad puntual (salida de un día).
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.model.domain;

// Importación de la clase para manejar fechas sin hora
import java.time.LocalDate;

/**
 * Clase que representa una reserva de actividad en una embarcación.
 * Una reserva es una salida puntual de una embarcación para una actividad específica.
 */
public class Reserva {
    // ID único de la reserva - identificador numérico incrementado
    private int reservaId_;
    // DNI del socio que realiza la reserva - identificador del socio
    private String dni_;
    // Matrícula de la embarcación reservada - código de identificación de la embarcación
    private String matricula_;
    // Fecha de la reserva - día específico en que se realiza la actividad
    private LocalDate fecha_;
    // Número de plazas reservadas en la actividad - cuántas personas viajan (sin incluir patrón)
    private int plazas_;
    // Propósito de la actividad - razón o tipo de actividad (pesca, paseo, entrenamiento, etc.)
    private String proposito_;
    // Precio total de la reserva - coste total a pagar por la reserva
    private float precio_;

    /**
     * Constructor vacío de la clase Reserva.
     * Se utiliza para crear instancias sin parámetros iniciales.
     */
    public Reserva() {}

    /**
     * Constructor parametrizado de Reserva.
     * Inicializa todas las propiedades de la reserva de una vez.
     * @param reservaId ID único de la reserva
     * @param dni DNI del socio que realiza la reserva
     * @param matricula Matrícula de la embarcación
     * @param fecha Fecha de la actividad
     * @param plazas Número de plazas reservadas
     * @param proposito Propósito de la actividad
     * @param precio Precio total de la reserva
     */
    public Reserva(int reservaId, String dni, String matricula, LocalDate fecha, int plazas, String proposito, float precio) {
        // Asigna el ID único de la reserva
        reservaId_ = reservaId;
        // Asigna el DNI del socio que realiza la reserva
        dni_ = dni;
        // Asigna la matrícula de la embarcación
        matricula_ = matricula;
        // Asigna la fecha de la actividad
        fecha_ = fecha;
        // Asigna el número de plazas reservadas
        plazas_ = plazas;
        // Asigna el propósito de la actividad
        proposito_ = proposito;
        // Asigna el precio total de la reserva
        precio_ = precio;
    }

    // Getter para obtener el ID de la reserva
    public int getReservaId() { return reservaId_; }
    // Setter para modificar el ID de la reserva
    public void setReservaId(int reservaId) { reservaId_ = reservaId; }

    // Getter para obtener el DNI del socio
    public String getDni() { return dni_; }
    // Setter para modificar el DNI del socio
    public void setDni(String dni) { dni_ = dni; }

    // Getter para obtener la matrícula de la embarcación
    public String getMatricula() { return matricula_; }
    // Setter para modificar la matrícula de la embarcación
    public void setMatricula(String matricula) { matricula_ = matricula; }

    // Getter para obtener la fecha de la reserva
    public LocalDate getFecha() { return fecha_; }
    // Setter para modificar la fecha de la reserva
    public void setFecha(LocalDate fecha) { fecha_ = fecha; }

    // Getter para obtener el número de plazas
    public int getPlazas() { return plazas_; }
    // Setter para modificar el número de plazas
    public void setPlazas(int plazas) { plazas_ = plazas; }

    // Getter para obtener el propósito de la actividad
    public String getProposito() { return proposito_; }
    // Setter para modificar el propósito de la actividad
    public void setProposito(String proposito) { proposito_ = proposito; }

    // Getter para obtener el precio total de la reserva
    public float getPrecio() { return precio_; }
    // Setter para modificar el precio total de la reserva
    public void setPrecio(float precio) { precio_ = precio; }
}
