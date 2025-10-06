package main.java.gm1_3.es.uco.pw.practica1.Clases;

import java.time.LocalDate;

public class Socio {
    private String dni_;
    private String nombre_;
    private String apellidos_;
    private LocalDate fechaNacimiento_;
    private String direccion_;
    private LocalDate fechaAlta_;
    private boolean esTitular_;
    private boolean esPatron_;

    public Socio() {}

    public Socio(String dni, String nombre, String apellidos, LocalDate fechaNacimiento,
                 String direccion, LocalDate fechaAlta, boolean esTitular, boolean esPatron) {
        nombre_ = nombre;
        apellidos_ = apellidos;
        dni_ = dni;
        fechaNacimiento_ = fechaNacimiento;
        direccion_ = direccion;
        fechaAlta_ = fechaAlta;
        esTitular_ = esTitular;
        esPatron_ = esPatron;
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

    public boolean isTitular() { return esTitular_; }
    public void setTitular(boolean esTitular) { esTitular_ = esTitular; }

    public boolean isTieneTituloPatron() { return esPatron_; }
    public void setTieneTituloPatron(boolean esPatron) { esPatron_ = esPatron; }
}