package gm1_3.es.uco.pw.practica1.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Controlador para la gestión de actividades del club.
 * Maneja vistas HTML y endpoints API para operaciones de actividades.
 */
@Controller
@RequestMapping("/actividades")
public class ActividadesController {

    // TODO: inyectar repositorio de actividades, embarcaciones y socios
    // private final ActividadRepository actividadRepo;
    // private final EmbarcacionRepository embarcacionRepo;
    // private final SocioInscripcionRepository socioRepo;

    /**
     * Listar todas las actividades.
     * @param model Modelo para pasar datos a la vista
     * @return Vista con listado de actividades
     */
    @GetMapping
    public String listarActividades(Model model) {
        // TODO: obtener actividades del repositorio
        // List<Actividad> actividades = actividadRepo.findAll();
        // model.addAttribute("actividades", actividades);
        model.addAttribute("actividades", List.of()); // temporal
        return "actividades/list";
    }

    /**
     * Mostrar formulario para nueva reserva de actividad.
     * @return Vista del formulario
     */
    @GetMapping("/nueva-reserva")
    public String mostrarFormularioNuevaActividad() {
        return "actividades/nueva-reserva";
    }

    /**
     * REST endpoint para reservar actividad.
     * Valida disponibilidad, patrón asignado y capacidad
     */
    @PostMapping("/api/actividades/reservar")
    @ResponseBody
    public ResponseEntity<?> reservarActividad(@RequestBody Object payload) {
        // TODO: implementar lógica completa
        // Validaciones:
        // - Embarcación debe tener patrón asignado
        // - Embarcación debe estar disponible en la fecha
        // - Capacidad suficiente
        // - Socio solicitante debe ser mayor de edad
        // Precio: 40€ por persona
        return ResponseEntity.ok("Endpoint reservarActividad (implementar con repositorio)");
    }
}
