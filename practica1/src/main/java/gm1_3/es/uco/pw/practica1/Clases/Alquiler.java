package main.java.gm1_3.es.uco.pw.practica1.Clases;

import java.time.LocalDate;

public class Alquiler {
    private int id_;
    private LocalDate fechaInicio_;
    private LocalDate fechaFin_;
    private int plazas_;
    private double precioTotal_;

    public Alquiler() {}

    public Alquiler(int id, LocalDate fechaInicio, LocalDate fechaFin, int plazas, double precioTotal) {
        id_ = id;
        fechaInicio_ = fechaInicio;
        fechaFin_ = fechaFin;
        plazas_ = plazas;
        precioTotal_ = precioTotal;
    }

    public int getId() { return id_; }
    public void setId(int id) { id_ = id; }

    public LocalDate getFechaInicio() { return fechaInicio_; }
    public void setFechaInicio(LocalDate fechaInicio) { fechaInicio_ = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin_; }
    public void setFechaFin(LocalDate fechaFin) { fechaFin_ = fechaFin; }

    public int getPlazas() { return plazas_; }
    public void setPlazas(int plazas) { plazas_ = plazas; }

    public double getPrecioTotal() { return precioTotal_; }
    public void setPrecioTotal(double precioTotal) { precioTotal_ = precioTotal; }
}
