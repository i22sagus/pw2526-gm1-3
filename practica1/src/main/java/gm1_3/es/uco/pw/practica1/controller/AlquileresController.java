package gm1_3.es.uco.pw.practica1.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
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
        List<Alquiler> todosAlquileres = alquilerRepo.findAllAlquileres();
        LocalDate hoy = LocalDate.now();
        
        List<Alquiler> alquileresFuturos = todosAlquileres.stream()
            .filter(alq -> alq.getFechaInicio() != null && !alq.getFechaInicio().isBefore(hoy))
            .toList();
        
        model.addAttribute("alquileres", alquileresFuturos);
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
    public String mostrarFormularioNuevaReserva(Model model) {
        List<Socio> sociosPatrones = socioRepo.findAllSocios().stream()
            .filter(Socio::isTituloPatron)
            .toList();
        
        List<Embarcacion> embarcaciones = alquilerRepo.findAllEmbarcaciones();
        
        model.addAttribute("sociosPatrones", sociosPatrones);
        model.addAttribute("embarcaciones", embarcaciones);
        
        return "alquileres/nueva-reserva";
    }

    /**
     * REST endpoint para crear nuevo alquiler.
     * Valida disponibilidad, capacidad y fechas
     */
    @PostMapping("/alquilar")
    public String alquilarEmbarcacion(
            @RequestParam String dniSocio,
            @RequestParam String matricula,
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin,
            @RequestParam int numPlazas,
            Model model
    ) {
        try {
            
            // 1. Validar que el socio existe y tiene título de patrón
            Socio socio = socioRepo.findSocioByDni(dniSocio);
            if (socio == null) {
                model.addAttribute("error", "No se encontró el socio con DNI: " + dniSocio);
                return mostrarFormularioNuevaReserva(model);
            }
            
            if (!socio.isTituloPatron()) {
                model.addAttribute("error", "El socio debe tener título de patrón para alquilar una embarcación");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // 2. Validar que la embarcación existe
            Embarcacion embarcacion = alquilerRepo.findEmbarcacionByMatricula(matricula);
            if (embarcacion == null) {
                model.addAttribute("error", "No se encontró la embarcación con matrícula: " + matricula);
                return mostrarFormularioNuevaReserva(model);
            }
            
            // 3. Validar fechas
            LocalDate inicio = LocalDate.parse(fechaInicio);
            LocalDate fin = LocalDate.parse(fechaFin);
            
            if (fin.isBefore(inicio)) {
                model.addAttribute("error", "La fecha de fin debe ser posterior a la fecha de inicio");
                return mostrarFormularioNuevaReserva(model);
            }
            
            if (inicio.isBefore(LocalDate.now())) {
                model.addAttribute("error", "La fecha de inicio no puede ser anterior a hoy");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // 4. Validar restricciones de temporada
            long dias = ChronoUnit.DAYS.between(inicio, fin) + 1; // +1 para incluir ambos días
            int mesInicio = inicio.getMonthValue();
            
            // Temporada baja: octubre (10) a abril (4)
            // Temporada alta: mayo (5) a septiembre (9)
            boolean esTemporadaBaja = (mesInicio >= 10 || mesInicio <= 4);
            
            if (esTemporadaBaja) {
                // Octubre a Abril: máximo 3 días
                if (dias > 3) {
                    model.addAttribute("error", "En temporada baja (octubre-abril) solo se puede alquilar por máximo 3 días. Días solicitados: " + dias);
                    return mostrarFormularioNuevaReserva(model);
                }
            } else {
                // Mayo a Septiembre: 1 o 2 semanas (7 o 14 días)
                if (dias != 7 && dias != 14) {
                    model.addAttribute("error", "En temporada alta (mayo-septiembre) solo se puede alquilar por 1 semana (7 días) o 2 semanas (14 días). Días solicitados: " + dias);
                    return mostrarFormularioNuevaReserva(model);
                }
            }
            
            // 5. Validar disponibilidad de la embarcación
            List<Alquiler> alquileresExistentes = alquilerRepo.findAllAlquileres();
            boolean estaDisponible = alquileresExistentes.stream()
                .noneMatch(alq -> alq.getMatricula().equals(matricula) &&
                    !(fin.isBefore(alq.getFechaInicio()) || inicio.isAfter(alq.getFechaFin())));
            
            if (!estaDisponible) {
                model.addAttribute("error", "La embarcación no está disponible en las fechas seleccionadas");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // 6. Validar capacidad (el socio titular navega, no cuenta el patrón empleado)
            // Por lo tanto, las plazas disponibles son las de la embarcación
            if (numPlazas < 1 || numPlazas > embarcacion.getPlazas()) {
                model.addAttribute("error", "El número de plazas debe estar entre 1 y " + embarcacion.getPlazas() + " (capacidad de la embarcación)");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // 7. Calcular precio total (20€ por persona al día)
            float precioTotal = numPlazas * dias * 20.0f;
            
            // 8. Generar ID único para el alquiler
            int nuevoId = alquileresExistentes.stream()
                .mapToInt(Alquiler::getAlquilerId)
                .max()
                .orElse(0) + 1;
            
            // 9. Crear y guardar el alquiler
            Alquiler nuevoAlquiler = new Alquiler(
                nuevoId,
                socio.getInscripcionId(),
                matricula,
                inicio,
                fin,
                numPlazas,
                precioTotal
            );
            
            alquilerRepo.addAlquiler(nuevoAlquiler);
            
            model.addAttribute("success", "Alquiler realizado con éxito. Precio total: €" + precioTotal);
            return "redirect:/alquileres";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al procesar el alquiler: " + e.getMessage());
            return mostrarFormularioNuevaReserva(model);
        }
    }
}
