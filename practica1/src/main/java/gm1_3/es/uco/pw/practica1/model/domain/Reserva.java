package gm1_3.es.uco.pw.practica1.model.domain;

import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;

public class Reserva {
    private int reservaId_;    // PK
    private int dni_;          // FK a tabla Socio
    private String matricula_; // FK a tabla Embarcacion
    private LocalDate fecha_;
    private int plazas_;
    private String proposito_;
    private float precio_;

    public Reserva() {}

    public Reserva(int reservaId, int dni, String matricula, LocalDate fecha, int plazas, String proposito, float precio) {
        reservaId_ = reservaId;
        dni_ = dni;
        matricula_ = matricula;
        fecha_ = fecha;
        plazas_ = plazas;
        proposito_ = proposito;
        precio_ = precio;
    }

    // Getters y Setters
    public int getReservaId() { return reservaId_; }
    public void setReservaId(int reservaId) { reservaId_ = reservaId; }

    public int getDni() { return dni_; }
    public void setDni(int dni) { dni_ = dni; }

    public String getMatricula() { return matricula_; }
    public void setMatricula(String matricula) { matricula_ = matricula; }

    public LocalDate getFecha() { return fecha_; }
    public void setFecha(LocalDate fecha) { fecha_ = fecha; }

    public int getPlazas() { return plazas_; }
    public void setPlazas(int plazas) { plazas_ = plazas; }

    public String getProposito() { return proposito_; }
    public void setProposito(String proposito) { proposito_ = proposito; }

    public float getPrecio() { return precio_; }
    public void setPrecio(float precio) { precio_ = precio; }
}
