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
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionAlquilerReservaRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador para la gestión de alquileres de embarcaciones.
 * Maneja vistas HTML y endpoints API para operaciones de alquiler.
 */
@Controller
@RequestMapping("/alquileres")
public class AlquileresController {

    private final EmbarcacionAlquilerReservaRepository alquilerRepo;
    private final SocioInscripcionRepository socioRepo;
    private final PatronRepository patronRepo;

    public AlquileresController(EmbarcacionAlquilerReservaRepository alquilerRepo, 
                                SocioInscripcionRepository socioRepo,
                                PatronRepository patronRepo) {
        this.alquilerRepo = alquilerRepo;
        this.socioRepo = socioRepo;
        this.patronRepo = patronRepo;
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
            
            // Guardar el patrón original (empleado)
            String patronOriginalId = embarcacion.getPatronId();
            
            // Verificar si el socio ya tiene un registro de patrón en la tabla PATRON
            if (!patronRepo.existsPatronByDni(dniSocio)) {
                // Crear registro de patrón de tipo "socio" para el socio
                patronRepo.createPatronSocio(socio);
            }
            
            // Asignar el socio como patrón de la embarcación durante el alquiler
            alquilerRepo.updatePatronEmbarcacion(matricula, dniSocio);
            
            Alquiler nuevoAlquiler = new Alquiler(
                nuevoId,
                socio.getInscripcionId(),
                matricula,
                inicio,
                fin,
                numPlazas,
                precioTotal,
                patronOriginalId  // Guardar patrón original
            );
            
            alquilerRepo.addAlquiler(nuevoAlquiler);
            
            model.addAttribute("success", "Alquiler realizado con éxito. Precio total: €" + precioTotal + ". Usted es ahora el patrón de la embarcación durante el alquiler.");
            return "redirect:/alquileres";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al procesar el alquiler: " + e.getMessage());
            return mostrarFormularioNuevaReserva(model);
        }
    }

    /**
     * Mostrar formulario para añadir viajeros a un alquiler.
     * Solo muestra socios disponibles
     */
    @GetMapping("/anadir-viajero")
    public String mostrarFormularioAnadirViajero(@RequestParam int alquilerId, Model model) {
        try {
            // Obtener el alquiler
            Alquiler alquiler = alquilerRepo.findAlquilerById(alquilerId);
            if (alquiler == null) {
                model.addAttribute("error", "No se encontró el alquiler con ID: " + alquilerId);
                return "redirect:/alquileres";
            }

            // Obtener todos los socios
            List<Socio> todosSocios = socioRepo.findAllSocios();
            
            // Obtener los DNIs de viajeros ya añadidos
            List<String> dnisViajeros = alquilerRepo.findDnisViajerosEnAlquiler(alquilerId);
            
            // Filtrar socios disponibles (que no estén ya como viajeros)
            List<Socio> sociosDisponibles = todosSocios.stream()
                .filter(socio -> !dnisViajeros.contains(socio.getDni()))
                .toList();

            // Verificar plazas disponibles
            int viajerosActuales = alquilerRepo.countViajerosEnAlquiler(alquilerId);
            int plazasDisponibles = alquiler.getPlazas() - viajerosActuales;

            model.addAttribute("alquiler", alquiler);
            model.addAttribute("sociosDisponibles", sociosDisponibles);
            model.addAttribute("viajerosActuales", viajerosActuales);
            model.addAttribute("plazasDisponibles", plazasDisponibles);
            
            return "alquileres/anadir-viajero";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar el formulario: " + e.getMessage());
            return "redirect:/alquileres";
        }
    }

    /**
     * Procesar la adición de un viajero a un alquiler
     */
    @PostMapping("/anadir-viajero")
    public String anadirViajero(
            @RequestParam int alquilerId,
            @RequestParam String dniSocio,
            Model model
    ) {
        try {
            // Validar que el alquiler existe
            Alquiler alquiler = alquilerRepo.findAlquilerById(alquilerId);
            if (alquiler == null) {
                model.addAttribute("error", "No se encontró el alquiler con ID: " + alquilerId);
                return "redirect:/alquileres";
            }

            // Validar que el socio existe
            Socio socio = socioRepo.findSocioByDni(dniSocio);
            if (socio == null) {
                model.addAttribute("error", "No se encontró el socio con DNI: " + dniSocio);
                return mostrarFormularioAnadirViajero(alquilerId, model);
            }

            // Validar que el socio no está ya registrado como viajero
            if (alquilerRepo.existeViajero(dniSocio, alquilerId)) {
                model.addAttribute("error", "Este socio ya está registrado como viajero en este alquiler");
                return mostrarFormularioAnadirViajero(alquilerId, model);
            }

            // Validar que hay plazas disponibles
            int viajerosActuales = alquilerRepo.countViajerosEnAlquiler(alquilerId);
            if (viajerosActuales >= alquiler.getPlazas()) {
                model.addAttribute("error", "No hay plazas disponibles en este alquiler");
                return mostrarFormularioAnadirViajero(alquilerId, model);
            }

            // Añadir el viajero
            alquilerRepo.addViajero(dniSocio, alquilerId);
            
            model.addAttribute("success", "Viajero añadido correctamente");
            return "redirect:/alquileres/mostrar-viajeros?alquilerId=" + alquilerId;
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al añadir viajero: " + e.getMessage());
            return mostrarFormularioAnadirViajero(alquilerId, model);
        }
    }

    /**
     * Mostrar todos los viajeros de un alquiler, incluyendo el patrón
     */
    @GetMapping("/mostrar-viajeros")
    public String mostrarViajeros(@RequestParam int alquilerId, Model model) {
        try {
            // Obtener el alquiler
            Alquiler alquiler = alquilerRepo.findAlquilerById(alquilerId);
            if (alquiler == null) {
                model.addAttribute("error", "No se encontró el alquiler con ID: " + alquilerId);
                return "redirect:/alquileres";
            }

            // Obtener la embarcación para saber quién es el patrón
            Embarcacion embarcacion = alquilerRepo.findEmbarcacionByMatricula(alquiler.getMatricula());
            Patron patron = null;
            if (embarcacion != null && embarcacion.getPatronId() != null) {
                patron = patronRepo.findByDni(embarcacion.getPatronId());
            }

            // Obtener los DNIs de viajeros
            List<String> dnisViajeros = alquilerRepo.findDnisViajerosEnAlquiler(alquilerId);
            
            // Obtener la información completa de los viajeros
            List<Socio> viajeros = dnisViajeros.stream()
                .map(dni -> socioRepo.findSocioByDni(dni))
                .filter(socio -> socio != null)
                .toList();

            model.addAttribute("alquiler", alquiler);
            model.addAttribute("embarcacion", embarcacion);
            model.addAttribute("patron", patron);
            model.addAttribute("viajeros", viajeros);
            
            return "alquileres/mostrar-viajeros";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los viajeros: " + e.getMessage());
            return "redirect:/alquileres";
        }
    }

    /**
     * Eliminar un viajero de un alquiler
     */
    @PostMapping("/eliminar-viajero")
    public String eliminarViajero(
            @RequestParam int alquilerId,
            @RequestParam String dniSocio,
            Model model
    ) {
        try {
            alquilerRepo.removeViajero(dniSocio, alquilerId);
            return "redirect:/alquileres/mostrar-viajeros?alquilerId=" + alquilerId;
        } catch (Exception e) {
            model.addAttribute("error", "Error al eliminar viajero: " + e.getMessage());
            return "redirect:/alquileres/mostrar-viajeros?alquilerId=" + alquilerId;
        }
    }

    /**
     * Finalizar un alquiler y restaurar el patrón empleado original a la embarcación
     */
    @PostMapping("/finalizar-alquiler")
    public String finalizarAlquiler(@RequestParam int alquilerId, Model model) {
        try {
            // Obtener el alquiler
            Alquiler alquiler = alquilerRepo.findAlquilerById(alquilerId);
            if (alquiler == null) {
                model.addAttribute("error", "No se encontró el alquiler con ID: " + alquilerId);
                return "redirect:/alquileres";
            }

            // Verificar que el alquiler tiene patrón original guardado
            if (alquiler.getPatronOriginalId() == null) {
                model.addAttribute("error", "El alquiler no tiene patrón original registrado");
                return "redirect:/alquileres";
            }

            List<String> dnisViajeros = alquilerRepo.findDnisViajerosEnAlquiler(alquilerId);
            for (String dni : dnisViajeros) {
                alquilerRepo.removeViajero(dni, alquilerId);
            }

            // Restaurar el patrón original (empleado) a la embarcación
            alquilerRepo.updatePatronEmbarcacion(alquiler.getMatricula(), alquiler.getPatronOriginalId());

            alquilerRepo.deleteAlquiler(alquilerId);

            model.addAttribute("success", "Alquiler finalizado correctamente. El patrón empleado ha sido restaurado y el alquiler ha sido eliminado.");
            return "redirect:/alquileres";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al finalizar alquiler: " + e.getMessage());
            return "redirect:/alquileres";
        }
    }
}
