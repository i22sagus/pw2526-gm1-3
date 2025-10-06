package main.java.gm1_3.es.uco.pw.practica1.Clases;

import java.time.LocalDate;

public class Reserva {
    private int id_;
    private LocalDate fechaActividad_;
    private String descripcion_;
    private int plazas_;
    private double precioTotal_;

    public Reserva() {}

    public Reserva(int id, LocalDate fechaActividad, String descripcion, int plazas, double precioTotal) {
        id_ = id;
        fechaActividad_ = fechaActividad;
        descripcion_ = descripcion;
        plazas_ = plazas;
        precioTotal_ = precioTotal;
    }

    // Getters y Setters
    public int getId() { return id_; }
    public void setId(int id) { id_ = id; }

    public LocalDate getFechaActividad() { return fechaActividad_; }
    public void setFechaActividad(LocalDate fechaActividad) { fechaActividad_ = fechaActividad; }

    public String getDescripcion() { return descripcion_; }
    public void setDescripcion(String descripcion) { descripcion_ = descripcion; }

    public int getPlazas() { return plazas_; }
    public void setPlazas(int plazas) { plazas_ = plazas; }

    public double getPrecioTotal() { return precioTotal_; }
    public void setPrecioTotal(double precioTotal) { precioTotal_ = precioTotal; }
}
