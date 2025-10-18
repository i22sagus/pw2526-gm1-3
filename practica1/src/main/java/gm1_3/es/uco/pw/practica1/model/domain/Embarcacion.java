package gm1_3.es.uco.pw.practica1.model.domain;

import org.springframework.jdbc.core.JdbcTemplate;

public class Embarcacion {
    private String matricula_;  // PK
    private String tipo_; 
    private String nombre_;     // UK (unique key)
    private int plazas_;
    private float eslora_;
    private float manga_;
    private float calado_;
    private int patronId_;      // FK a tabla Patron

    public Embarcacion() {}

    public Embarcacion(String matricula, String tipo, String nombre, int plazas, float eslora, float manga, float calado, int patronId) {
        matricula_ = matricula;
        tipo_ = tipo;
        nombre_ = nombre;
        plazas_ = plazas;
        eslora_ = eslora;
        manga_ = manga;
        calado_ = calado;
        patronId_ = patronId;
    }

    // Getters y Setters
    public String getMatricula() { return matricula_; }
    public void setMatricula(String matricula) { matricula_ = matricula; }

    public String getTipo() { return tipo_; }
    public void setTipo(String tipo) { tipo_ = tipo; }

    public String getNombre() { return nombre_; }
    public void setNombre(String nombre) { nombre_ = nombre; }

    public int getPlazas() { return plazas_; }
    public void setPlazas(int plazas) { plazas_ = plazas; }

    public float getEslora() { return eslora_; }
    public void setEslora(float eslora) { eslora_ = eslora; }

    public float getManga() { return manga_; }
    public void setManga(float manga) { manga_ = manga; }

    public float getCalado() { return calado_; }
    public void setCalado(float calado) { calado_ = calado; }

    public int getPatronId() { return patronId_; }
    public void setPatronId(int patronId) { patronId_ = patronId; }

}
