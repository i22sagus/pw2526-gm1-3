package main.java.gm1_3.es.uco.pw.practica1.Clases;

import java.time.LocalDate;

public class Patron {
    private String dni_;
    private String nombre_;
    private String apellidos_;
    private LocalDate fechaNacimiento_;
    private LocalDate fechaTitulo_;

    public Patron() {}

    public Patron(String dni, String nombre, String apellidos, LocalDate fechaNacimiento, LocalDate fechaTitulo) {
        nombre_ = nombre;
        apellidos_ = apellidos;
        dni_ = dni;
        fechaNacimiento_ = fechaNacimiento;
        fechaTitulo_ = fechaTitulo;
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

    public LocalDate getFechaExpedicionTitulo() { return fechaTitulo_; }
    public void setFechaExpedicionTitulo(LocalDate fechaExpedicionTitulo) { fechaTitulo_ = fechaTitulo; }
}
