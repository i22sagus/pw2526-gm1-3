// ================================================================================
// ARCHIVO: PatronesController.java
// PROPÓSITO: Controlador que gestiona todas las operaciones de patrones
// FUNCIONALIDAD: Listar patrones, dar de alta nuevos patrones, validar edad,
//                proporcionar endpoints API para acceso a datos
// ================================================================================

package gm1_3.es.uco.pw.practica1.controller;

// Importaciones para manejo de fechas
import java.time.DateTimeException;
import java.time.LocalDate;
// Importaciones para trabajar con listas
import java.util.List;

// Importaciones de Spring Framework para controladores y respuestas HTTP
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

// Importaciones de clases de dominio
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
// Importaciones de repositorios
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;

// Anotación que marca esta clase como controlador Spring MVC
@Controller
// Define la ruta base /patrones para todos los métodos
@RequestMapping("/patrones")
public class PatronesController {

    // Repositorio para acceder a datos de patrones
    private final PatronRepository patronRepo;

    /**
     * Constructor que inyecta la dependencia del repositorio de patrones
     */
    public PatronesController(PatronRepository patronRepo) {
        // Asigna el repositorio de patrones
        this.patronRepo = patronRepo;
    }

    /**
     * Método que lista todos los patrones registrados
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista con la lista de patrones
     */
    @GetMapping
    public String listarPatrones(Model model) {
        // Obtiene todos los patrones de la base de datos
        List<Patron> patrones = patronRepo.findAll();
        // Añade los patrones al modelo para que la vista pueda acceder a ellos
        model.addAttribute("patrones", patrones);
        // Devuelve la vista que muestra la lista de patrones
        return "patrones/list";
    }

    /**
     * Método que muestra el formulario para crear un nuevo patrón
     * @return nombre de la vista del formulario
     */
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevoPatron() {
        // Devuelve la vista del formulario para crear un nuevo patrón
        return "patrones/nueva";
    }

    /**
     * Método POST que guarda un nuevo patrón en la base de datos
     * Valida que sea mayor de 18 años y que el DNI sea único
     * @param dni DNI único del patrón
     * @param nombre Nombre del patrón
     * @param apellidos Apellidos del patrón
     * @param fechaNacimiento Fecha de nacimiento en formato yyyy-MM-dd
     * @param fechaExpedicion Fecha de expedición del título en formato yyyy-MM-dd
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista o página de error
     */
    @PostMapping("/guardar")
    public String guardarPatron(
            @RequestParam String dni,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String fechaNacimiento,
            @RequestParam String fechaExpedicion,
            Model model
    ) {
        try {
            // Busca si ya existe un patrón con ese DNI
            Patron existente = patronRepo.findByDni(dni);
            // Si el patrón ya existe, muestra un error
            if (existente != null) {
                model.addAttribute("error", "Ya existe un patrón registrado con el DNI: " + dni);
                return "error";
            }

            // Convierte las fechas del formato string a objetos LocalDate
            LocalDate fn = LocalDate.parse(fechaNacimiento);
            LocalDate fe = LocalDate.parse(fechaExpedicion);

            // Calcula la fecha de hace 18 años para validar la mayoría de edad
            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            // Verifica que el patrón sea mayor de 18 años
            if (fn.isAfter(hace18Anos)) {
                model.addAttribute("error", "El patrón debe ser mayor de 18 años.");
                return "error";
            }

            // Crea un nuevo objeto Patron con los datos proporcionados
            Patron patron = new Patron(dni, nombre, apellidos, fn, fe, "empleado");
            // Inserta el patrón en la base de datos
            int rows = patronRepo.addPatron(patron);
            
            // Si la inserción fue exitosa
            if (rows > 0) {
                // Redirige a la lista de patrones
                return "redirect:/patrones";
            } else {
                // Si hubo error, muestra un mensaje
                model.addAttribute("error", "No se pudo insertar el patrón en la base de datos.");
                return "error";
            }
        } catch (DateTimeException dte) {
            // Si el formato de fecha es inválido
            model.addAttribute("error", "Formato de fecha inválido. Use yyyy-MM-dd.");
            return "error";
        } catch (Exception ex) {
            // Si ocurre cualquier otra excepción
            model.addAttribute("error", "Error al insertar patrón: " + ex.getMessage());
            return "error";
        }
    }

    /**
     * Endpoint API que retorna la lista de todos los patrones en formato JSON
     * @return ResponseEntity con la lista de patrones
     */
    @GetMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<Patron>> apiListarPatrones() {
        // Obtiene todos los patrones de la base de datos
        List<Patron> patrones = patronRepo.findAll();
        // Devuelve una respuesta HTTP 200 OK con la lista de patrones en formato JSON
        return ResponseEntity.ok(patrones);
    }
}
