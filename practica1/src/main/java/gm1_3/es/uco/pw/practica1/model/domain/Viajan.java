package gm1_3.es.uco.pw.practica1.model.domain;

/**
 * Representa la relación N:M entre SOCIO y ALQUILER
 * Tabla VIAJAN
 */
public class Viajan {
    private String dni_;          // FK a SOCIO
    private int alquilerId_;      // FK a ALQUILER

    public Viajan() {}

    public Viajan(String dni, int alquilerId) {
        dni_ = dni;
        alquilerId_ = alquilerId;
    }

    // Getters y Setters
    public String getDni() { return dni_; }
    public void setDni(String dni) { dni_ = dni; }

    public int getAlquilerId() { return alquilerId_; }
    public void setAlquilerId(int alquilerId) { alquilerId_ = alquilerId; }
}
