// ================================================================================
// ARCHIVO: Viajan.java
// PROPÓSITO: Clase de dominio que representa la relación muchos a muchos entre viajeros y alquileres
// FUNCIONALIDAD: Almacena la información de qué socio viaja en qué alquiler
//                (tabla de relación VIAJAN en la base de datos)
// ================================================================================

package gm1_3.es.uco.pw.practica1.model.domain;

/**
 * Clase que representa la asociación entre un socio (viajero) y un alquiler.
 * Esta tabla de relación indica qué socios viajan en cada alquiler específico.
 * Es una relación muchos a muchos: un socio puede viajar en varios alquileres,
 * y un alquiler puede tener varios socios viajando.
 */
public class Viajan {
    // DNI del socio que viaja - identifica al socio en la tabla SOCIO
    private String dni_;
    // ID del alquiler en el que viaja - identifica el alquiler en la tabla ALQUILER
    private int alquilerId_;

    /**
     * Constructor vacío de la clase Viajan.
     * Se utiliza para crear instancias sin parámetros iniciales.
     * Útil para frameworks de mapeo de objetos a bases de datos.
     */
    public Viajan() {}

    /**
     * Constructor parametrizado de Viajan.
     * Inicializa la relación entre un socio y un alquiler con sus datos.
     * @param dni DNI del socio que viaja
     * @param alquilerId ID del alquiler en el que viaja
     */
    public Viajan(String dni, int alquilerId) {
        // Asigna el DNI del socio viajero a la variable de instancia
        dni_ = dni;
        // Asigna el ID del alquiler a la variable de instancia
        alquilerId_ = alquilerId;
    }

    /**
     * Getter que retorna el DNI del socio viajero
     * @return String con el DNI del socio
     */
    public String getDni() { 
        // Devuelve el DNI almacenado en la variable dni_
        return dni_; 
    }

    /**
     * Setter que modifica el DNI del socio viajero
     * @param dni Nuevo valor del DNI
     */
    public void setDni(String dni) { 
        // Asigna el nuevo DNI a la variable dni_
        dni_ = dni; 
    }

    /**
     * Getter que retorna el ID del alquiler
     * @return int con el ID del alquiler
     */
    public int getAlquilerId() { 
        // Devuelve el ID del alquiler almacenado
        return alquilerId_; 
    }

    /**
     * Setter que modifica el ID del alquiler
     * @param alquilerId Nuevo valor del ID del alquiler
     */
    public void setAlquilerId(int alquilerId) { 
        // Asigna el nuevo ID del alquiler a la variable
        alquilerId_ = alquilerId; 
    }
}
