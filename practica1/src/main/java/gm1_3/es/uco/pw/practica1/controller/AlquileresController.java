package gm1_3.es.uco.pw.practica1.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionAlquilerReservaRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;

/**
 * Controlador para la gestión de alquileres de embarcaciones.
 * Maneja vistas HTML y endpoints API para operaciones de alquiler.
 */
@Controller
@RequestMapping("/alquileres")
public class AlquileresController {

    private final EmbarcacionAlquilerReservaRepository alquilerRepo;
    private final SocioInscripcionRepository socioRepo;

    public AlquileresController(EmbarcacionAlquilerReservaRepository alquilerRepo, SocioInscripcionRepository socioRepo) {
        this.alquilerRepo = alquilerRepo;
        this.socioRepo = socioRepo;
    }

    /**
     * Listar todos los alquileres futuros.
     * @param model Modelo para pasar datos a la vista
     * @return Vista con listado de alquileres
     */
    @GetMapping
    public String listarAlquileres(Model model) {
        List<Alquiler> alquileres = alquilerRepo.findAllAlquileres();
        model.addAttribute("alquileres", alquileres);
        return "alquileres/list";
    }

    /**
     * Mostrar vista para buscar embarcaciones disponibles.
     * @return Vista de búsqueda
     */
    @GetMapping("/buscar-disponibles")
    public String mostrarBuscadorDisponibles() {
        return "alquileres/buscar-disponibles";
    }

    /**
     * Procesar búsqueda de disponibilidad
     */
    @GetMapping("/buscar-disponibles-resultados")
    public String buscarDisponibles(
            @RequestParam String desde,
            @RequestParam String hasta,
            Model model
    ) {
        try {
            LocalDate fechaInicio = LocalDate.parse(desde);
            LocalDate fechaFin = LocalDate.parse(hasta);

            if (fechaFin.isBefore(fechaInicio)) {
                model.addAttribute("error", "La fecha de fin debe ser posterior a la fecha de inicio");
                return "alquileres/buscar-disponibles";
            }

            List<Embarcacion> todasEmbarcaciones = alquilerRepo.findAllEmbarcaciones();
            List<Alquiler> todosAlquileres = alquilerRepo.findAllAlquileres();
            
            // Filtrar embarcaciones que no tienen alquileres en el rango de fechas
            List<Embarcacion> disponibles = todasEmbarcaciones.stream()
                .filter(emb -> {
                    // Verificar si la embarcación está alquilada en el rango de fechas
                    boolean estaAlquilada = todosAlquileres.stream()
                        .anyMatch(alq -> alq.getMatricula().equals(emb.getMatricula()) &&
                            !(fechaFin.isBefore(alq.getFechaInicio()) || fechaInicio.isAfter(alq.getFechaFin())));
                    return !estaAlquilada;
                })
                .toList();
            
            model.addAttribute("disponibles", disponibles);
            model.addAttribute("desde", desde);
            model.addAttribute("hasta", hasta);
        } catch (Exception e) {
            model.addAttribute("error", "Error al buscar embarcaciones: " + e.getMessage());
        }
        return "alquileres/buscar-disponibles";
    }

    /**
     * Mostrar formulario para nueva reserva de alquiler.
     * @return Vista del formulario
     */
    @GetMapping("/nueva-reserva")
    public String mostrarFormularioNuevaReserva() {
        return "alquileres/nueva-reserva";
    }

    /**
     * REST endpoint para buscar embarcaciones por fechas.
     * @param desde Fecha de inicio
     * @param hasta Fecha de fin
     * @return Lista de embarcaciones disponibles en formato JSON
     */
    @GetMapping("/api/alquileres/buscar-por-fecha")
    @ResponseBody
    public ResponseEntity<?> buscarEmbarcacionPorFecha(@RequestParam String desde, @RequestParam String hasta) {
        // TODO: implementar lógica
        return ResponseEntity.ok("Endpoint buscarEmbarcacionPorFecha (implementar con repositorio)");
    }

    /**
     * REST endpoint para crear nuevo alquiler.
     * Valida disponibilidad, capacidad y fechas
     */
    @PostMapping("/api/alquileres/alquilar")
    @ResponseBody
    public ResponseEntity<?> alquilarEmbarcacion(@RequestBody Object payload) {
        // TODO: implementar lógica completa
        // Validaciones:
        // - Socio debe tener título de patrón
        // - Embarcación debe estar disponible
        // - Capacidad suficiente
        // - Restricciones de fechas según temporada
        return ResponseEntity.ok("Endpoint alquilarEmbarcacion (implementar con repositorio)");
    }

    /**
     * REST endpoint para listar alquileres.
     * @return Lista de alquileres en formato JSON
     */
    @GetMapping("/api/alquileres/listar")
    @ResponseBody
    public ResponseEntity<?> listarAlquileres() {
        // TODO: implementar lógica
        return ResponseEntity.ok("Endpoint listarAlquileres (implementar con repositorio)");
    }
}
