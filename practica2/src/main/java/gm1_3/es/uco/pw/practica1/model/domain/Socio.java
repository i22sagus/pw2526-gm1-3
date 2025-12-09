/*
 * ================================================================================
 * ARCHIVO: Socio.java
 * PROPÓSITO: Clase de dominio que representa un socio del club náutico.
 * FUNCIONALIDAD: Almacena información personal del socio, su inscripción
 *                y su estado como patrón.
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.model.domain;
// Importación de la clase para manejar fechas sin hora
import java.time.LocalDate;

/**
 * Clase que representa un socio del club náutico.
 * Contiene información personal del socio, su inscripción y sus atributos.
 */
public class Socio {
    // DNI único del socio - identificador legal de la persona
    private String dni_;
    // Nombre del socio - primer nombre del socio
    private String nombre_;
    // Apellidos del socio - apellidos completos del socio
    private String apellidos_;
    // Fecha de nacimiento del socio - cuándo nació el socio
    private LocalDate fechaNacimiento_;
    // Dirección del socio - domicilio actual del socio
    private String direccion_;
    // Fecha de alta del socio en el club - cuándo se afilió al club
    private LocalDate fechaAlta_;
    // Indica si el socio tiene título de patrón - si puede comandar embarcaciones
    private boolean tituloPatron_;
    // Indica si el socio es titular de la inscripción - si es el responsable
    private boolean esTitular_;
    // ID de la inscripción a la que pertenece el socio - referencia a su grupo
    private int inscripcionId_;

    /**
     * Constructor vacío de la clase Socio.
     * Se utiliza para crear instancias sin parámetros iniciales.
     */
    public Socio() {}

    /**
     * Constructor parametrizado de Socio.
     * Inicializa todas las propiedades del socio de una vez.
     * @param dni DNI único del socio
     * @param nombre Nombre del socio
     * @param apellidos Apellidos del socio
     * @param fechaNacimiento Fecha de nacimiento del socio
     * @param direccion Dirección del socio
     * @param fechaAlta Fecha de alta en el club
     * @param tituloPatron Indica si tiene título de patrón
     * @param esTitular Indica si es titular de la inscripción
     * @param inscripcionId ID de la inscripción
     */
    public Socio(String dni, String nombre, String apellidos, LocalDate fechaNacimiento,
                 String direccion, LocalDate fechaAlta, boolean tituloPatron, boolean esTitular, int inscripcionId) {
        // Asigna el DNI único del socio
        dni_ = dni;
        // Asigna el nombre del socio
        nombre_ = nombre;
        // Asigna los apellidos del socio
        apellidos_ = apellidos;
        // Asigna la fecha de nacimiento
        fechaNacimiento_ = fechaNacimiento;
        // Asigna la dirección del socio
        direccion_ = direccion;
        // Asigna la fecha de alta en el club
        fechaAlta_ = fechaAlta;
        // Asigna el estado de patrón del socio
        tituloPatron_ = tituloPatron;
        // Asigna el estado de titular del socio
        esTitular_ = esTitular;
        // Asigna el ID de inscripción del socio
        inscripcionId_ = inscripcionId;
    }

    // Getter para obtener el DNI del socio
    public String getDni() { return dni_; }
    // Setter para modificar el DNI del socio
    public void setDni(String dni) { dni_ = dni; }

    // Getter para obtener el nombre del socio
    public String getNombre() { return nombre_; }
    // Setter para modificar el nombre del socio
    public void setNombre(String nombre) { nombre_ = nombre; }

    // Getter para obtener los apellidos del socio
    public String getApellidos() { return apellidos_; }
    // Setter para modificar los apellidos del socio
    public void setApellidos(String apellidos) { apellidos_ = apellidos; }

    // Getter para obtener la fecha de nacimiento del socio
    public LocalDate getFechaNacimiento() { return fechaNacimiento_; }
    // Setter para modificar la fecha de nacimiento del socio
    public void setFechaNacimiento(LocalDate fechaNacimiento) { fechaNacimiento_ = fechaNacimiento; }

    // Getter para obtener la dirección del socio
    public String getDireccion() { return direccion_; }
    // Setter para modificar la dirección del socio
    public void setDireccion(String direccion) { direccion_ = direccion; }

    // Getter para obtener la fecha de alta del socio
    public LocalDate getFechaAlta() { return fechaAlta_; }
    // Setter para modificar la fecha de alta del socio
    public void setFechaAlta(LocalDate fechaAlta) { fechaAlta_ = fechaAlta; }

    // Getter para obtener el estado de patrón del socio
    public boolean isTituloPatron() { return tituloPatron_; }
    // Setter para modificar el estado de patrón del socio
    public void setTituloPatron(boolean tituloPatron) { tituloPatron_ = tituloPatron; }

    // Getter para obtener el estado de titular del socio
    public boolean isEsTitular() { return esTitular_; }
    // Setter para modificar el estado de titular del socio
    public void setEsTitular(boolean esTitular) { esTitular_ = esTitular; }

    // Getter para obtener el ID de inscripción del socio
    public int getInscripcionId() { return inscripcionId_; }
    // Setter para modificar el ID de inscripción del socio
    public void setInscripcionId(int inscripcionId) { inscripcionId_ = inscripcionId; }
}
