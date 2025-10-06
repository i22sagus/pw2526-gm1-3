package main.java.gm1_3.es.uco.pw.practica1.Clases;

public class Embarcacion {
    private String matricula_;
    private String tipo_; 
    private String nombre_;
    private int plazas_;
    private double dimensiones_;

    public Embarcacion() {}

    public Embarcacion(String matricula, String tipo, String nombre, int plazas, double dimensiones) {
        matricula_ = matricula;
        tipo_ = tipo;
        nombre_ = nombre;
        plazas_ = plazas;
        dimensiones_ = dimensiones;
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

    public double getDimensiones() { return dimensiones_; }
    public void setDimensiones() { dimensiones_ = dimensiones;}

}
