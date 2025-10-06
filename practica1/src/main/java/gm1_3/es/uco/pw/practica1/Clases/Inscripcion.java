package main.java.gm1_3.es.uco.pw.practica1.Clases;

import java.time.LocalDate;

public class Inscripcion {
    private int idInscripcion_;
    private String tipo_; // "INDIVIDUAL" o "FAMILIAR"
    private double cuota_;
    private LocalDate fechaCreacion_;
    
    public Inscripcion() {}

    public Inscripcion(int idInscripcion, String tipo, double cuota, LocalDate fechaCreacion) {
        idInscripcion_ = idInscripcion;
        tipo_ = tipo;
        cuota_ = cuota;
        fechaCreacion_ = fechaCreacion;
    }

    // Getters y Setters
    public int getIdInscripcion() { return idInscripcion_; }
    public void setIdInscripcion(int idInscripcion) { idInscripcion_ = idInscripcion; }

    public String getTipo() { return tipo_; }
    public void setTipo(String tipo) { tipo_ = tipo; }

    public double getCuota() { return cuota_; }
    public void setCuota(double cuota) {
        if (cuota < 0) {
            throw new IllegalArgumentException("La cuota no puede ser negativa.");
        }
        cuota_ = cuota;
    }

    public LocalDate getFechaCreacion() { return fechaCreacion_; }
    public void setFechaCreacion(LocalDate fechaCreacion) { fechaCreacion_ = fechaCreacion; }
}
