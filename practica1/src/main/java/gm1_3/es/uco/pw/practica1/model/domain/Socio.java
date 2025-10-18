package gm1_3.es.uco.pw.practica1.model.domain;
import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;

public class Socio {
    private String dni_;                // PK
    private String nombre_;
    private String apellidos_;
    private LocalDate fechaNacimiento_;
    private String direccion_;
    private LocalDate fechaAlta_;
    private boolean tituloPatron_;      // ¿Patrón náutico?
    private boolean esTitular_;         // ¿Titular de inscripción?
    private int inscripcionId_;         // FK a tabla Inscripcion

    public Socio() {}

    public Socio(String dni, String nombre, String apellidos, LocalDate fechaNacimiento,
                 String direccion, LocalDate fechaAlta, boolean tituloPatron, boolean esTitular, int inscripcionId) {
        dni_ = dni;
        nombre_ = nombre;
        apellidos_ = apellidos;
        fechaNacimiento_ = fechaNacimiento;
        direccion_ = direccion;
        fechaAlta_ = fechaAlta;
        tituloPatron_ = tituloPatron;
        esTitular_ = esTitular;
        inscripcionId_ = inscripcionId;
    }

    // Getters y Setters
    public String getDni() { return dni_; }
    public void setDni(String dni) { dni_ = dni; }

    public String getNombre() { return nombre_; }
    public void setNombre(String nombre) { nombre_ = nombre; }

    public String getApellidos() { return apellidos_; }
    public void setApellidos(String apellidos) { apellidos_ = apellidos; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento_; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { fechaNacimiento_ = fechaNacimiento; }

    public String getDireccion() { return direccion_; }
    public void setDireccion(String direccion) { direccion_ = direccion; }

    public LocalDate getFechaAlta() { return fechaAlta_; }
    public void setFechaAlta(LocalDate fechaAlta) { fechaAlta_ = fechaAlta; }

    public boolean isTituloPatron() { return tituloPatron_; }
    public void setTituloPatron(boolean tituloPatron) { tituloPatron_ = tituloPatron; }

    public boolean isEsTitular() { return esTitular_; }
    public void setEsTitular(boolean esTitular) { esTitular_ = esTitular; }

    public int getInscripcionId() { return inscripcionId_; }
    public void setInscripcionId(int inscripcionId) { inscripcionId_ = inscripcionId; }
}