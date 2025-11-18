/*
 * ================================================================================
 * ARCHIVO: Embarcacion.java
 * PROPÓSITO: Clase de dominio que representa una embarcación del club.
 * FUNCIONALIDAD: Almacena información sobre una embarcación incluyendo sus
 *                características técnicas y su patrón asignado.
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.model.domain;

/**
 * Clase que representa una embarcación en el club náutico.
 * Contiene información técnica de la embarcación y su asignación a un patrón.
 */
public class Embarcacion {
    // Matrícula única de la embarcación - identificador único a nivel nacional
    private String matricula_;
    // Tipo de embarcación - categoría (velero, motonave, yate, etc.)
    private String tipo_;
    // Nombre de la embarcación - nombre asignado por el propietario/club
    private String nombre_;
    // Número de plazas disponibles - cuántas personas pueden viajar (incluyendo patrón)
    private int plazas_;
    // Eslora de la embarcación en metros - longitud total de la embarcación
    private float eslora_;
    // Manga de la embarcación en metros - ancho máximo de la embarcación
    private float manga_;
    // Calado de la embarcación en metros - profundidad del casco bajo el agua
    private float calado_;
    // DNI del patrón asignado a la embarcación - identifica quién la comanda
    private String patronId_;

    /**
     * Constructor vacío de la clase Embarcacion.
     * Se utiliza para crear instancias sin parámetros iniciales.
     */
    public Embarcacion() {}

    /**
     * Constructor parametrizado de Embarcacion.
     * Inicializa todas las propiedades de la embarcación de una vez.
     * @param matricula Matrícula única de la embarcación
     * @param tipo Tipo de embarcación
     * @param nombre Nombre de la embarcación
     * @param plazas Número de plazas disponibles
     * @param eslora Eslora en metros
     * @param manga Manga en metros
     * @param calado Calado en metros
     * @param patronId DNI del patrón asignado
     */
    public Embarcacion(String matricula, String tipo, String nombre, int plazas, float eslora, float manga, float calado, String patronId) {
        // Asigna la matrícula única de la embarcación
        matricula_ = matricula;
        // Asigna el tipo de embarcación (clasificación)
        tipo_ = tipo;
        // Asigna el nombre de la embarcación
        nombre_ = nombre;
        // Asigna el número de plazas (capacidad total)
        plazas_ = plazas;
        // Asigna la eslora (longitud) de la embarcación
        eslora_ = eslora;
        // Asigna la manga (ancho) de la embarcación
        manga_ = manga;
        // Asigna el calado (profundidad del casco) de la embarcación
        calado_ = calado;
        // Asigna el DNI del patrón responsable de la embarcación
        patronId_ = patronId;
    }

    // Getter para obtener la matrícula de la embarcación
    public String getMatricula() { return matricula_; }
    // Setter para modificar la matrícula de la embarcación
    public void setMatricula(String matricula) { matricula_ = matricula; }

    // Getter para obtener el tipo de embarcación
    public String getTipo() { return tipo_; }
    // Setter para modificar el tipo de embarcación
    public void setTipo(String tipo) { tipo_ = tipo; }

    // Getter para obtener el nombre de la embarcación
    public String getNombre() { return nombre_; }
    // Setter para modificar el nombre de la embarcación
    public void setNombre(String nombre) { nombre_ = nombre; }

    // Getter para obtener el número de plazas
    public int getPlazas() { return plazas_; }
    // Setter para modificar el número de plazas
    public void setPlazas(int plazas) { plazas_ = plazas; }

    // Getter para obtener la eslora de la embarcación
    public float getEslora() { return eslora_; }
    // Setter para modificar la eslora de la embarcación
    public void setEslora(float eslora) { eslora_ = eslora; }

    // Getter para obtener la manga de la embarcación
    public float getManga() { return manga_; }
    // Setter para modificar la manga de la embarcación
    public void setManga(float manga) { manga_ = manga; }

    // Getter para obtener el calado de la embarcación
    public float getCalado() { return calado_; }
    // Setter para modificar el calado de la embarcación
    public void setCalado(float calado) { calado_ = calado; }

    // Getter para obtener el DNI del patrón asignado
    public String getPatronId() { return patronId_; }
    // Setter para modificar el DNI del patrón asignado a la embarcación
    public void setPatronId(String patronId) { patronId_ = patronId; }
}
