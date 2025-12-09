/*
 * ================================================================================
 * ARCHIVO: Practica1Application.java
 * PROPÓSITO: Clase principal de la aplicación Spring Boot que inicia el servidor.
 * FUNCIONALIDAD: Punto de entrada de la aplicación que carga toda la configuración
 *                de Spring Boot y lanza el servidor web.
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1;

// Importación de la anotación para indicar que esta es la aplicación Spring Boot
import org.springframework.boot.SpringApplication;
// Importación de la anotación que marca esta clase como aplicación Spring Boot
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Anotación que marca esta clase como la principal de una aplicación Spring Boot
// Activa la configuración automática, el escaneo de componentes y la configuración de propiedades
@SpringBootApplication
public class Practica1Application {

	/**
	 * Método principal de la aplicación.
	 * Este método es el punto de entrada que ejecuta la aplicación Spring Boot.
	 * @param args Argumentos de línea de comandos que pueden pasarse a la aplicación
	 */
	public static void main(String[] args) {
		// Inicia la aplicación Spring Boot utilizando la clase actual como configuración
		SpringApplication.run(Practica1Application.class, args);
	}

}
