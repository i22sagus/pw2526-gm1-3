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

import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionAlquilerReservaRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador para la gestión de embarcaciones y patrones.
 * Maneja vistas HTML y endpoints API para operaciones CRUD de embarcaciones.
 */
@Controller
@RequestMapping("/embarcaciones")
public class EmbarcacionesController {

    private final EmbarcacionAlquilerReservaRepository embarcRepo;
    private final PatronRepository patronRepo;

    public EmbarcacionesController(EmbarcacionAlquilerReservaRepository embarcRepo, PatronRepository patronRepo) {
        this.embarcRepo = embarcRepo;
        this.patronRepo = patronRepo;
    }

    /**
     * Listar todas las embarcaciones registradas.
     * @param model Modelo para pasar datos a la vista
     * @return Vista con listado de embarcaciones
     */
    @GetMapping
    public String listarEmbarcaciones(Model model) {
        List<Embarcacion> embarcaciones = embarcRepo.findAllEmbarcaciones();
        model.addAttribute("embarcaciones", embarcaciones);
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
    /**
     * Agregar endpoint para filtrar por tipo
     */
    @GetMapping("/filtrar-tipo")
    public String filtrarPorTipo(@RequestParam(required = false) String tipo, Model model) {
        List<Embarcacion> todas = embarcRepo.findAllEmbarcaciones();
        if (todas == null) todas = List.of(); 

        if (tipo != null && !tipo.isEmpty()) {
            List<Embarcacion> resultados = todas.stream()
                    .filter(e -> tipo.equalsIgnoreCase(e.getTipo()))
                    .toList();
            model.addAttribute("resultados", resultados);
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
        Embarcacion emb = embarcRepo.findEmbarcacionByMatricula(matricula);
        if (emb == null) {
            model.addAttribute("error", "Embarcación no encontrada: " + matricula);
            return "error";
        }
        model.addAttribute("embarcacion", emb);
        
        List<Patron> patronesDisponibles = patronRepo.findAvailablePatrones();
        model.addAttribute("patrones", patronesDisponibles);
        
        return "embarcaciones/asignar-patron";
    }

    /**
     * Agregar REST endpoints para API
     */

    @PostMapping("/alta")
    @ResponseBody
    public ResponseEntity<?> darAltaEmbarcacion(
            @RequestParam String matricula,
            @RequestParam String nombre,
            @RequestParam String tipo,
            @RequestParam int plazas,
            @RequestParam float eslora,
            @RequestParam float manga,
            @RequestParam float calado) {

        // Validar unicidad
        var existente = embarcRepo.findEmbarcacionByMatricula(matricula);
        boolean nombreExistente = embarcRepo.findAllEmbarcaciones().stream()
                .anyMatch(e -> e.getNombre().equalsIgnoreCase(nombre));

        if (existente != null || nombreExistente) {
            return ResponseEntity.badRequest().body("❌ Matrícula o nombre ya registrados.");
        }

        // Crear e insertar
        var nueva = new Embarcacion();
        nueva.setMatricula(matricula);
        nueva.setNombre(nombre);
        nueva.setTipo(tipo);
        nueva.setPlazas(plazas);
        nueva.setEslora(eslora);
        nueva.setManga(manga);
        nueva.setCalado(calado);
        
        Patron patronDisponible = patronRepo.findAvailablePatron();
        if (patronDisponible != null) {
            nueva.setPatronId(patronDisponible.getDniPatron());
            int filas = embarcRepo.addEmbarcacion(nueva);
            if (filas > 0) {
                return ResponseEntity.ok("✅ Embarcación registrada correctamente. " +
                        "Patrón asignado: " + patronDisponible.getNombre() + " " + patronDisponible.getApellidos());
            }
        } else {
            // Si no hay patrón disponible, crear la embarcación sin patrón
            nueva.setPatronId(null);
            int filas = embarcRepo.addEmbarcacion(nueva);
            if (filas > 0) {
                return ResponseEntity.ok("✅ Embarcación registrada correctamente. " +
                        "⚠️ No hay patrón disponible en este momento.");
            }
        }
        
        return ResponseEntity.internalServerError().body("Error al registrar en la base de datos.");
    }

    @PostMapping("/api/embarcaciones/patron/alta")
    public ResponseEntity<?> darAltaPatron(@RequestBody Object payload) {
        // TODO: implementar lógica
        return ResponseEntity.ok("Endpoint darAltaPatron (implementar con repositorio)");
    }

    @PostMapping("/api/embarcaciones/asociar-patron")
    @ResponseBody
    public String asociarPatron(@RequestParam String matricula, @RequestParam String dniPatron) {
        System.out.println("[v0] asociarPatron called - matricula: " + matricula + ", dniPatron: " + dniPatron);
        
        Embarcacion emb = embarcRepo.findEmbarcacionByMatricula(matricula);
        if (emb == null) {
            System.out.println("[v0] Embarcación no encontrada");
            return "❌ Embarcación no encontrada: " + matricula;
        }
        System.out.println("[v0] Embarcación encontrada: " + emb.getNombre());
        
        Patron patron = patronRepo.findByDniPatron(dniPatron);
        if (patron == null) {
            System.out.println("[v0] Patrón no encontrado");
            return "❌ Patrón no encontrado con DNI: " + dniPatron;
        }
        System.out.println("[v0] Patrón encontrado: " + patron.getNombre());
        
        Embarcacion embarcacionActual = embarcRepo.findEmbarcacionByPatron(dniPatron);
        if (embarcacionActual != null && !embarcacionActual.getMatricula().equals(matricula)) {
            System.out.println("[v0] Patrón ya asignado a otra embarcación");
            return "❌ Este patrón ya está asignado a otra embarcación: " + embarcacionActual.getMatricula();
        }
        
        emb.setPatronId(dniPatron);
        System.out.println("[v0] About to update embarcacion - patronId: " + emb.getPatronId() + ", matricula: " + emb.getMatricula());
        
        int filas = embarcRepo.updateEmbarcacion(emb);
        System.out.println("[v0] Update result - rows affected: " + filas);
        
        if (filas > 0) {
            String mensaje = "✅ Patrón asignado correctamente: " + patron.getNombre() + " " + patron.getApellidos();
            System.out.println("[v0] Success: " + mensaje);
            return mensaje;
        } else {
            System.out.println("[v0] Error: Update returned 0 rows");
            return "❌ Error al asignar el patrón.";
        }
    }

    @GetMapping("/api/embarcaciones/tipo/{tipo}")
    public ResponseEntity<?> consultarEmbarcacionesPorTipo(@PathVariable String tipo) {
        // TODO: implementar lógica
        return ResponseEntity.ok("Endpoint consultarEmbarcacionesPorTipo (implementar con repositorio)");
    }
}
