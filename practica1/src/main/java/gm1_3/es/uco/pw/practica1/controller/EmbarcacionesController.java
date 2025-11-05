package gm1_3.es.uco.pw.practica1.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador para la gestión de embarcaciones y patrones.
 * Maneja vistas HTML y endpoints API para operaciones CRUD de embarcaciones.
 */
@Controller
@RequestMapping("/embarcaciones")
public class EmbarcacionesController {

    // TODO: inyectar el repositorio de embarcaciones y patrones
    // private final EmbarcacionRepository embarcRepo;
    // private final PatronRepository patronRepo;

    /**
     * Listar todas las embarcaciones registradas.
     * @param model Modelo para pasar datos a la vista
     * @return Vista con listado de embarcaciones
     */
    @GetMapping
    public String listarEmbarcaciones(Model model) {
        // TODO: obtener lista de embarcaciones del repositorio
        // List<Embarcacion> embarcaciones = embarcRepo.findAll();
        // model.addAttribute("embarcaciones", embarcaciones);
        model.addAttribute("embarcaciones", List.of()); // temporal
        return "embarcaciones/list";
    }

    /**
     * Mostrar formulario para registrar nueva embarcación.
     * @return Vista del formulario
     */
    @GetMapping("/nueva")
    public String mostrarFormularioNuevaEmbarcacion() {
        return "embarcaciones/nueva";
    }

    /**
     * Mostrar vista de filtrado por tipo.
     * @param model Modelo para pasar datos a la vista
     * @return Vista de filtrado
     */
    @GetMapping("/filtrar-tipo")
    public String mostrarFiltroTipo(Model model) {
        return "embarcaciones/filtrar-tipo";
    }

    /**
     * Agregar endpoint para filtrar por tipo
     */
    @GetMapping("/filtrar-tipo-resultados")
    public String filtrarPorTipo(@RequestParam String tipo, Model model) {
        try {
            // TODO: implementar lógica de filtrado
            // List<Embarcacion> resultados = embarcRepo.findByTipo(tipo);
            List<?> resultados = List.of(); // temporal
            model.addAttribute("resultados", resultados);
        } catch (Exception e) {
            model.addAttribute("error", "Error al filtrar embarcaciones: " + e.getMessage());
        }
        return "embarcaciones/filtrar-tipo";
    }

    /**
     * Mostrar vista para asignar patrón a embarcación.
     * @param matricula Matrícula de la embarcación
     * @param model Modelo para pasar datos a la vista
     * @return Vista de asignación de patrón
     */
    @GetMapping("/{matricula}/asignar-patron")
    public String mostrarAsignarPatron(@PathVariable String matricula, Model model) {
        // TODO: obtener embarcación por matrícula
        // Embarcacion emb = embarcRepo.findByMatricula(matricula);
        // model.addAttribute("embarcacion", emb);
        model.addAttribute("embarcacion", new Object()); // temporal
        return "embarcaciones/asignar-patron";
    }

    /**
     * Agregar REST endpoints para API
     */
    @PostMapping("/api/embarcaciones/alta")
    public ResponseEntity<?> darAltaEmbarcacion(@RequestBody Object payload) {
        // TODO: implementar lógica
        return ResponseEntity.ok("Endpoint darAltaEmbarcacion (implementar con repositorio)");
    }

    @PostMapping("/api/embarcaciones/patron/alta")
    public ResponseEntity<?> darAltaPatron(@RequestBody Object payload) {
        // TODO: implementar lógica
        return ResponseEntity.ok("Endpoint darAltaPatron (implementar con repositorio)");
    }

    @PostMapping("/api/embarcaciones/asociar-patron")
    public ResponseEntity<?> asociarPatron(@RequestParam String matricula, @RequestParam String dniPatron) {
        // TODO: implementar lógica
        return ResponseEntity.ok("Endpoint asociarPatron (implementar con repositorio)");
    }

    @GetMapping("/api/embarcaciones/tipo/{tipo}")
    public ResponseEntity<?> consultarEmbarcacionesPorTipo(@PathVariable String tipo) {
        // TODO: implementar lógica
        return ResponseEntity.ok("Endpoint consultarEmbarcacionesPorTipo (implementar con repositorio)");
    }
}
