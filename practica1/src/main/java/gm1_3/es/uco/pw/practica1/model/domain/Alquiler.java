package gm1_3.es.uco.pw.practica1.model.domain;

import java.time.LocalDate;

public class Alquiler {
    private int alquilerId_;        // PK
    private int inscripcionId_;     // FK a tabla Inscripcion
    private String matricula_;      // FK a tabla Embarcacion
    private LocalDate fechaInicio_;
    private LocalDate fechaFin_;
    private int plazas_;
    private float precioTotal_;
    private String patronOriginalId_; // DNI del patrón empleado original

    public Alquiler() {}

    public Alquiler(int alquilerId, int inscripcionId, String matricula, LocalDate fechaInicio, LocalDate fechaFin, int plazas, float precioTotal) {
        alquilerId_ = alquilerId;
        inscripcionId_ = inscripcionId;
        matricula_ = matricula;
        fechaInicio_ = fechaInicio;
        fechaFin_ = fechaFin;
        plazas_ = plazas;
        precioTotal_ = precioTotal;
    }

    public Alquiler(int alquilerId, int inscripcionId, String matricula, LocalDate fechaInicio, LocalDate fechaFin, int plazas, float precioTotal, String patronOriginalId) {
        alquilerId_ = alquilerId;
        inscripcionId_ = inscripcionId;
        matricula_ = matricula;
        fechaInicio_ = fechaInicio;
        fechaFin_ = fechaFin;
        plazas_ = plazas;
        precioTotal_ = precioTotal;
        patronOriginalId_ = patronOriginalId;
    }

    // Getters y Setters
    public int getAlquilerId() { return alquilerId_; }
    public void setAlquilerId(int alquilerId) { alquilerId_ = alquilerId; }

    public int getInscripcionId() { return inscripcionId_; }
    public void setInscripcionId(int inscripcionId) { inscripcionId_ = inscripcionId; }

    public String getMatricula() { return matricula_; }
    public void setMatricula(String matricula) { matricula_ = matricula; }

    public LocalDate getFechaInicio() { return fechaInicio_; }
    public void setFechaInicio(LocalDate fechaInicio) { fechaInicio_ = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin_; }
    public void setFechaFin(LocalDate fechaFin) { fechaFin_ = fechaFin; }

    public int getPlazas() { return plazas_; }
    public void setPlazas(int plazas) { plazas_ = plazas; }

    public float getPrecioTotal() { return precioTotal_; }
    public void setPrecioTotal(float precioTotal) { precioTotal_ = precioTotal; }

    public String getPatronOriginalId() { return patronOriginalId_; }
    public void setPatronOriginalId(String patronOriginalId) { patronOriginalId_ = patronOriginalId; }
}
