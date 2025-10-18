package gm1_3.es.uco.pw.practica1.model.domain;

import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;

public class Inscripcion {
    private int inscripcionId_;      // PK
    private String tipo_;            // "individual" o "familiar"
    private float cuota_;
    private LocalDate fechaCreacion_;
    
    public Inscripcion() {}

    public Inscripcion(int inscripcionId, String tipo, float cuota, LocalDate fechaCreacion) {
        inscripcionId_ = inscripcionId;
        tipo_ = tipo;
        cuota_ = cuota;
        fechaCreacion_ = fechaCreacion;
    }

    // Getters y Setters
    public int getInscripcionId() { return inscripcionId_; }
    public void setInscripcionId(int inscripcionId) { inscripcionId_ = inscripcionId; }

    public String getTipo() { return tipo_; }
    public void setTipo(String tipo) { tipo_ = tipo; }

    public float getCuota() { return cuota_; }
    public void setCuota(float cuota) {
        if (cuota < 0) {
            throw new IllegalArgumentException("La cuota no puede ser negativa.");
        }
        cuota_ = cuota;
    }

    public LocalDate getFechaCreacion() { return fechaCreacion_; }
    public void setFechaCreacion(LocalDate fechaCreacion) { fechaCreacion_ = fechaCreacion; }
}
