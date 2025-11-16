/*
 * ================================================================================
 * ARCHIVO: HomeController.java
 * PROPÓSITO: Controlador que gestiona la página de inicio de la aplicación.
 * FUNCIONALIDAD: Proporciona estadísticas generales del sistema incluyendo número 
 *                de socios, inscripciones, patrones, embarcaciones, alquileres y actividades.
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.controller;

// Importación de anotación que indica que esta clase es un controlador Spring MVC
import org.springframework.stereotype.Controller;
// Importación del modelo que se pasa a la vista
import org.springframework.ui.Model;
// Importación de anotación para mapear solicitudes GET a métodos
import org.springframework.web.bind.annotation.GetMapping;

// Importación del repositorio para acceder a datos de socios e inscripciones
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;
// Importación del repositorio para acceder a datos de patrones
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;
// Importación del repositorio para acceder a datos de embarcaciones, alquileres y reservas
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionAlquilerReservaRepository;

// Anotación que indica que esta clase es un controlador que procesa solicitudes HTTP
@Controller
public class HomeController {

    /**
     * Método: HomeController (Constructor)
     * Propósito: Inicializa el controlador con las dependencias necesarias mediante inyección.
     * Parámetros: Tres repositorios inyectados por Spring
     * Utilidad: Permite que el controlador acceda a los datos de la base de datos
     */
    
    // Variable que almacena el repositorio de socios e inscripciones mediante inyección de dependencia
    private final SocioInscripcionRepository repo;
    // Variable que almacena el repositorio de patrones mediante inyección de dependencia
    private final PatronRepository patronRepo;
    // Variable que almacena el repositorio de embarcaciones, alquileres y reservas mediante inyección de dependencia
    private final EmbarcacionAlquilerReservaRepository embarcacionRepo;

    /**
     * Constructor que recibe los repositorios como parámetros e inicializa las variables de instancia.
     * @param repo Repositorio para gestionar socios e inscripciones
     * @param patronRepo Repositorio para gestionar patrones
     * @param embarcacionRepo Repositorio para gestionar embarcaciones, alquileres y reservas
     */
    public HomeController(SocioInscripcionRepository repo, PatronRepository patronRepo, 
                         EmbarcacionAlquilerReservaRepository embarcacionRepo) {
        // Asigna el repositorio de socios e inscripciones al atributo de la clase
        this.repo = repo;
        // Asigna el repositorio de patrones al atributo de la clase
        this.patronRepo = patronRepo;
        // Asigna el repositorio de embarcaciones, alquileres y reservas al atributo de la clase
        this.embarcacionRepo = embarcacionRepo;
    }

    /**
     * Método: home
     * Propósito: Gestiona la solicitud GET a la ruta raíz "/" de la aplicación.
     * Parámetros: Model model - Objeto que contiene los atributos para pasar a la vista
     * Utilidad: Obtiene estadísticas del sistema y las pasa a la vista para mostrarlas
     * Retorno: String - Nombre de la vista "home" a renderizar
     */
    @GetMapping("/")
    public String home(Model model) {
        // Añade un mensaje de bienvenida al modelo para mostrarlo en la vista
        model.addAttribute("message", "Bienvenido - HomeController");
        try {
            // Obtiene la lista de todos los socios del repositorio
            // Cuenta el número total de socios y lo añade al modelo
            model.addAttribute("numSocios", repo.findAllSocios().size());
            
            // Obtiene la lista de todas las inscripciones del repositorio
            // Cuenta el número total de inscripciones y lo añade al modelo
            model.addAttribute("numInscripciones", repo.findAllInscripciones().size());
            
            // Obtiene la lista de todos los patrones del repositorio
            // Cuenta el número total de patrones y lo añade al modelo
            model.addAttribute("numPatrones", patronRepo.findAll().size());
            
            // Obtiene la lista de todas las embarcaciones del repositorio
            // Cuenta el número total de embarcaciones y lo añade al modelo
            model.addAttribute("numEmbarcaciones", embarcacionRepo.findAllEmbarcaciones().size());
            
            // Obtiene la lista de todos los alquileres del repositorio
            // Cuenta el número total de alquileres y lo añade al modelo
            model.addAttribute("numAlquileres", embarcacionRepo.findAllAlquileres().size());
            
            // Obtiene la lista de todas las reservas (actividades) del repositorio
            // Cuenta el número total de actividades y lo añade al modelo
            model.addAttribute("numActividades", embarcacionRepo.findAllReservas().size());
        } catch (Exception e) {
            // Si ocurre una excepción durante la obtención de datos, se captura silenciosamente
            // Esto permite que la página se muestre aunque haya un error en los datos
        }
        // Retorna el nombre de la vista que será renderizada con los atributos del modelo
        return "home";
    }
}
