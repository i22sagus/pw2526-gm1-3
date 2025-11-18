/*
 * ================================================================================
 * ARCHIVO: Patron.java
 * PROPÓSITO: Clase de dominio que representa un patrón de embarcaciones.
 * FUNCIONALIDAD: Almacena información sobre un patrón que puede comandar
 *                embarcaciones del club náutico.
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.model.domain;

// Importación de la clase para manejar fechas sin hora
import java.time.LocalDate;

/**
 * Clase que representa un patrón de embarcaciones en el club náutico.
 * Un patrón es un profesional cualificado para comandar embarcaciones.
 */
public class Patron {
    // DNI único del patrón - identificador de la persona como patrón
    private String dniPatron_;
    // Nombre del patrón - primer nombre del patrón
    private String nombre_;
    // Apellidos del patrón - apellidos completos del patrón
    private String apellidos_;
    // Fecha de nacimiento del patrón - cuándo nació el patrón
    private LocalDate fechaNacimiento_;
    // Fecha de expedición del título de patrón - cuándo se obtuvo el título
    private LocalDate fechaTitulo_;
    // Tipo de patrón - puede ser "empleado" (patrón del club) o "socio" (socio con título de patrón)
    private String tipo_;

    /**
     * Constructor vacío de la clase Patron.
     * Se utiliza para crear instancias sin parámetros iniciales.
     */
    public Patron() {}

    /**
     * Constructor de Patron sin tipo especificado.
     * Útil cuando se crea un patrón sin especificar su tipo.
     * @param dniPatron DNI único del patrón
     * @param nombre Nombre del patrón
     * @param apellidos Apellidos del patrón
     * @param fechaNacimiento Fecha de nacimiento
     * @param fechaTitulo Fecha de expedición del título
     */
    public Patron(String dniPatron, String nombre, String apellidos, LocalDate fechaNacimiento, LocalDate fechaTitulo) {
        // Asigna el DNI único del patrón
        dniPatron_ = dniPatron;
        // Asigna el nombre del patrón
        nombre_ = nombre;
        // Asigna los apellidos del patrón
        apellidos_ = apellidos;
        // Asigna la fecha de nacimiento
        fechaNacimiento_ = fechaNacimiento;
        // Asigna la fecha de expedición del título
        fechaTitulo_ = fechaTitulo;
    }

    /**
     * Constructor parametrizado de Patron con tipo.
     * Inicializa todas las propiedades del patrón incluyendo su tipo.
     * @param dniPatron DNI único del patrón
     * @param nombre Nombre del patrón
     * @param apellidos Apellidos del patrón
     * @param fechaNacimiento Fecha de nacimiento
     * @param fechaTitulo Fecha de expedición del título
     * @param tipo Tipo de patrón ("empleado" o "socio")
     */
    public Patron(String dniPatron, String nombre, String apellidos, LocalDate fechaNacimiento, LocalDate fechaTitulo, String tipo) {
        // Asigna el DNI único del patrón
        dniPatron_ = dniPatron;
        // Asigna el nombre del patrón
        nombre_ = nombre;
        // Asigna los apellidos del patrón
        apellidos_ = apellidos;
        // Asigna la fecha de nacimiento
        fechaNacimiento_ = fechaNacimiento;
        // Asigna la fecha de expedición del título
        fechaTitulo_ = fechaTitulo;
        // Asigna el tipo de patrón (empleado o socio)
        tipo_ = tipo;
    }

    // Getter para obtener el DNI del patrón
    public String getDniPatron() { return dniPatron_; }
    // Setter para modificar el DNI del patrón
    public void setDniPatron(String dniPatron) { dniPatron_ = dniPatron; }

    // Getter para obtener el nombre del patrón
    public String getNombre() { return nombre_; }
    // Setter para modificar el nombre del patrón
    public void setNombre(String nombre) { nombre_ = nombre; }

    // Getter para obtener los apellidos del patrón
    public String getApellidos() { return apellidos_; }
    // Setter para modificar los apellidos del patrón
    public void setApellidos(String apellidos) { apellidos_ = apellidos; }

    // Getter para obtener la fecha de nacimiento del patrón
    public LocalDate getFechaNacimiento() { return fechaNacimiento_; }
    // Setter para modificar la fecha de nacimiento del patrón
    public void setFechaNacimiento(LocalDate fechaNacimiento) { fechaNacimiento_ = fechaNacimiento; }

    // Getter para obtener la fecha de expedición del título
    public LocalDate getFechaTitulo() { return fechaTitulo_; }
    // Setter para modificar la fecha de expedición del título
    public void setFechaTitulo(LocalDate fechaTitulo) { fechaTitulo_ = fechaTitulo; }

    // Getter para obtener el tipo de patrón
    public String getTipo() { return tipo_; }
    // Setter para modificar el tipo de patrón
    public void setTipo(String tipo) { tipo_ = tipo; }
}
