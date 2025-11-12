package gm1_3.es.uco.pw.practica1.controller;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Reserva;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionAlquilerReservaRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;

/**
 * Controlador para la gestión de actividades del club.
 * Maneja vistas HTML y endpoints API para operaciones de actividades.
 */
@Controller
@RequestMapping("/actividades")
public class ActividadesController {

    @Autowired
    private EmbarcacionAlquilerReservaRepository embarcacionAlquilerReservaRepo;
    
    @Autowired
    private SocioInscripcionRepository socioInscripcionRepo;

    /**
     * Listar todas las actividades (reservas) que no estén en el pasado.
     * Ahora filtra actividades con fecha anterior a hoy
     * @param model Modelo para pasar datos a la vista
     * @return Vista con listado de actividades
     */
    @GetMapping
    public String listarActividades(Model model) {
        List<Reserva> reservas = embarcacionAlquilerReservaRepo.findAllReservas();
        LocalDate hoy = LocalDate.now();
        List<Reserva> reservasValidas = reservas.stream()
            .filter(r -> !r.getFecha().isBefore(hoy))
            .toList();
        model.addAttribute("actividades", reservasValidas);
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
     * REST endpoint para obtener embarcaciones disponibles con patrón.
     * @return Lista de embarcaciones que pueden ser reservadas
     */
    @PostMapping("/api/embarcaciones-disponibles")
    @ResponseBody
    public ResponseEntity<?> obtenerEmbarcacionesDisponibles(@RequestBody Map<String, String> payload) {
        String fechaStr = payload.get("fecha");
        LocalDate fecha = LocalDate.parse(fechaStr);
        
        List<Embarcacion> embarcaciones = embarcacionAlquilerReservaRepo.findAllEmbarcaciones();
        List<Embarcacion> conPatron = embarcaciones.stream()
            .filter(e -> e.getPatronId() != null && !e.getPatronId().isEmpty())
            .filter(e -> estaDisponibleEnFecha(e.getMatricula(), fecha))
            .toList();
        
        return ResponseEntity.ok(conPatron);
    }

    /**
     * REST endpoint para reservar actividad.
     * Valida disponibilidad, patrón asignado, capacidad y edad del socio.
     * Añade validación de fecha (no puede ser anterior a hoy)
     */
    @PostMapping("/api/actividades/reservar")
    @ResponseBody
    public ResponseEntity<?> reservarActividad(@RequestBody Map<String, Object> payload) {
        try {
            String dniSocio = ((String) payload.get("dniSocio")).trim();
            String matricula = ((String) payload.get("matricula")).trim();
            String fechaStr = (String) payload.get("fecha");
            int plazas = ((Number) payload.get("numPlazas")).intValue();
            String proposito = ((String) payload.get("proposito")).trim();
            
            LocalDate fecha = LocalDate.parse(fechaStr);
            LocalDate hoy = LocalDate.now();
            
            if (fecha.isBefore(hoy)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "No se puede reservar una actividad con fecha anterior a hoy"
                ));
            }
            
            // Validación 1: Socio existe y es mayor de edad
            Socio socio = socioInscripcionRepo.findSocioByDni(dniSocio);
            if (socio == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "El socio con DNI " + dniSocio + " no existe"
                ));
            }
            
            if (!esIndividuoMayorDeEdad(socio)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "El socio debe ser mayor de edad para reservar una actividad"
                ));
            }
            
            // Validación 2: Embarcación existe y tiene patrón
            Embarcacion embarcacion = embarcacionAlquilerReservaRepo.findEmbarcacionByMatricula(matricula);
            if (embarcacion == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "La embarcación con matrícula " + matricula + " no existe"
                ));
            }
            
            if (embarcacion.getPatronId() == null || embarcacion.getPatronId().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "La embarcación " + matricula + " no tiene patrón asignado"
                ));
            }
            
            // Validación 3: Embarcación disponible en la fecha
            if (!estaDisponibleEnFecha(matricula, fecha)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "La embarcación no está disponible en la fecha " + fecha
                ));
            }
            
            // Validación 4: Capacidad suficiente (descontar 1 plaza para el patrón)
            int plazasDisponibles = embarcacion.getPlazas() - 1;
            if (plazas > plazasDisponibles) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Plazas insuficientes. Disponibles: " + plazasDisponibles + ", solicitadas: " + plazas
                ));
            }
            
            Reserva reserva = new Reserva();
            reserva.setReservaId(generarIdReserva());
            reserva.setDni(dniSocio);
            reserva.setMatricula(matricula);
            reserva.setFecha(fecha);
            reserva.setPlazas(plazas);
            reserva.setProposito(proposito);
            reserva.setPrecio(plazas * 40.0f); // 40€ por persona
            
            embarcacionAlquilerReservaRepo.addReserva(reserva);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "mensaje", "Reserva realizada exitosamente",
                "reservaId", reserva.getReservaId(),
                "precioTotal", reserva.getPrecio()
            ));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Error al procesar la reserva: " + e.getMessage()
            ));
        }
    }

    /**
     * Comprueba si una embarcación está disponible en una fecha.
     * No debe haber reservas ni alquileres en esa fecha.
     */
    private boolean estaDisponibleEnFecha(String matricula, LocalDate fecha) {
        List<Reserva> reservas = embarcacionAlquilerReservaRepo.findAllReservas();
        boolean hasReservaEnFecha = reservas.stream()
            .anyMatch(r -> r.getMatricula().equals(matricula) && r.getFecha().equals(fecha));
        
        if (hasReservaEnFecha) return false;
        
        List<Alquiler> alquileres = embarcacionAlquilerReservaRepo.findAllAlquileres();
        boolean hasAlquilerEnFecha = alquileres.stream()
            .anyMatch(a -> a.getMatricula().equals(matricula) && 
                          a.getFechaInicio() != null && a.getFechaFin() != null &&
                          !fecha.isBefore(a.getFechaInicio()) && !fecha.isAfter(a.getFechaFin()));
        
        return !hasAlquilerEnFecha;
    }

    /**
     * Comprueba si un socio es un individuo mayor de edad.
     * Mayor de edad = nació hace más de 18 años.
     */
    private boolean esIndividuoMayorDeEdad(Socio socio) {
        if (socio.getFechaNacimiento() == null) {
            return false;
        }
        
        Period periodo = Period.between(socio.getFechaNacimiento(), LocalDate.now());
        return periodo.getYears() >= 18;
    }

    /**
     * Genera un ID único para la reserva de forma secuencial.
     * Sistema mejorado: asigna el ID secuencial más bajo disponible,
     * reutilizando espacios dejados por eliminaciones anteriores.
     * Esto asegura que los IDs sean contiguos desde cero.
     */
    private int generarIdReserva() {
        List<Reserva> todasLasReservas = embarcacionAlquilerReservaRepo.findAllReservas();
        
        if (todasLasReservas.isEmpty()) {
            return 0; // Comenzar desde 0
        }
        
        // Ordenar IDs existentes
        int[] idsExistentes = todasLasReservas.stream()
            .mapToInt(Reserva::getReservaId)
            .sorted()
            .toArray();
        
        // Buscar el primer hueco disponible o el siguiente ID
        for (int i = 0; i <= idsExistentes.length; i++) {
            if (i < idsExistentes.length) {
                if (idsExistentes[i] != i) {
                    return i; // Encontrado hueco
                }
            } else {
                return i; // Siguiente ID secuencial
            }
        }
        
        return 0;
    }
}
