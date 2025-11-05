package gm1_3.es.uco.pw.practica1.model.domain;

import java.time.LocalDate;

public class Patron {
    private String dniPatron_;      // PK
    private String nombre_;
    private String apellidos_;
    private LocalDate fechaNacimiento_;
    private LocalDate fechaTitulo_;
    private String tipo_;           // "socio" o "empleado"

    public Patron() {}

    public Patron(String dniPatron, String nombre, String apellidos, LocalDate fechaNacimiento, LocalDate fechaTitulo) {
        dniPatron_ = dniPatron;
        nombre_ = nombre;
        apellidos_ = apellidos;
        fechaNacimiento_ = fechaNacimiento;
        fechaTitulo_ = fechaTitulo;
    }

    public Patron(String dniPatron, String nombre, String apellidos, LocalDate fechaNacimiento, LocalDate fechaTitulo, String tipo) {
        dniPatron_ = dniPatron;
        nombre_ = nombre;
        apellidos_ = apellidos;
        fechaNacimiento_ = fechaNacimiento;
        fechaTitulo_ = fechaTitulo;
        tipo_ = tipo;
    }

    // Getters y Setters    
    public String getDniPatron() { return dniPatron_; }
    public void setDniPatron(String dniPatron) { dniPatron_ = dniPatron; }

    public String getNombre() { return nombre_; }
    public void setNombre(String nombre) { nombre_ = nombre; }

    public String getApellidos() { return apellidos_; }
    public void setApellidos(String apellidos) { apellidos_ = apellidos; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento_; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { fechaNacimiento_ = fechaNacimiento; }

    public LocalDate getFechaTitulo() { return fechaTitulo_; }
    public void setFechaTitulo(LocalDate fechaTitulo) { fechaTitulo_ = fechaTitulo; }

    public String getTipo() { return tipo_; }
    public void setTipo(String tipo) { tipo_ = tipo; }
}
