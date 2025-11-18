package gm1_3.es.uco.pw.practica1.controller;

// ================================================================================
// ARCHIVO: ActividadesController.java
// PROPÓSITO: Controlador que gestiona todas las operaciones relacionadas con actividades
// FUNCIONALIDAD: Maneja búsqueda de embarcaciones disponibles, creación de actividades,
//                gestión de viajeros, finalización de actividades y control de disponibilidad
// ================================================================================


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
 * Controlador que gestiona todas las actividades relacionadas con reservas de embarcaciones.
 * Permite listar reservas futuras, crear nuevas reservas, y validar disponibilidad de embarcaciones.
 */
@Controller
@RequestMapping("/actividades")
public class ActividadesController {

    // Inyección de dependencia del repositorio de embarcaciones, alquileres y reservas
    @Autowired
    private EmbarcacionAlquilerReservaRepository embarcacionAlquilerReservaRepo;
    
    // Inyección de dependencia del repositorio de socios e inscripciones
    @Autowired
    private SocioInscripcionRepository socioInscripcionRepo;

    /**
     * Método que lista todas las actividades (reservas) con fecha a partir de hoy.
     * Filtra las reservas para mostrar solo las futuras.
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista "actividades/list"
     */
    @GetMapping
    public String listarActividades(Model model) {
        // Obtiene todas las reservas del repositorio
        List<Reserva> reservas = embarcacionAlquilerReservaRepo.findAllReservas();
        // Obtiene la fecha actual
        LocalDate hoy = LocalDate.now();
        // Filtra las reservas que tengan una fecha igual o posterior a hoy
        List<Reserva> reservasValidas = reservas.stream()
            .filter(r -> !r.getFecha().isBefore(hoy))
            .toList();
        // Añade las reservas válidas al modelo
        model.addAttribute("actividades", reservasValidas);
        // Retorna el nombre de la vista
        return "actividades/list";
    }

    /**
     * Método que muestra el formulario para crear una nueva reserva (actividad).
     * @return nombre de la vista "actividades/nueva-reserva"
     */
    @GetMapping("/nueva-reserva")
    public String mostrarFormularioNuevaActividad() {
        // Retorna la vista del formulario para nueva reserva
        return "actividades/nueva-reserva";
    }

    /**
     * Método que obtiene las embarcaciones disponibles para una fecha específica.
     * Solo retorna embarcaciones que tengan patrón asignado y estén disponibles.
     * @param payload Mapa con la fecha de la reserva solicitada
     * @return ResponseEntity con la lista de embarcaciones disponibles
     */
    @PostMapping("/api/embarcaciones-disponibles")
    @ResponseBody
    public ResponseEntity<?> obtenerEmbarcacionesDisponibles(@RequestBody Map<String, String> payload) {
        // Extrae la fecha del payload como String
        String fechaStr = payload.get("fecha");
        // Convierte el String de fecha a LocalDate
        LocalDate fecha = LocalDate.parse(fechaStr);
        
        // Obtiene todas las embarcaciones del repositorio
        List<Embarcacion> embarcaciones = embarcacionAlquilerReservaRepo.findAllEmbarcaciones();
        // Filtra las embarcaciones que tengan patrón asignado y estén disponibles en la fecha
        List<Embarcacion> conPatron = embarcaciones.stream()
            .filter(e -> e.getPatronId() != null && !e.getPatronId().isEmpty())
            .filter(e -> estaDisponibleEnFecha(e.getMatricula(), fecha))
            .toList();
        
        // Retorna la lista de embarcaciones disponibles como respuesta JSON
        return ResponseEntity.ok(conPatron);
    }

    /**
     * Método que procesa una solicitud de reserva de actividad.
     * Valida todos los datos del socio, embarcación y disponibilidad antes de crear la reserva.
     * @param payload Mapa con los datos de la reserva (DNI, matrícula, fecha, plazas, propósito)
     * @return ResponseEntity con el resultado de la operación
     */
    @PostMapping("/api/actividades/reservar")
    @ResponseBody
    public ResponseEntity<?> reservarActividad(@RequestBody Map<String, Object> payload) {
        try {
            // Extrae y limpia el DNI del socio del payload
            String dniSocio = ((String) payload.get("dniSocio")).trim();
            // Extrae y limpia la matrícula de la embarcación del payload
            String matricula = ((String) payload.get("matricula")).trim();
            // Extrae la fecha de la reserva del payload
            String fechaStr = (String) payload.get("fecha");
            // Extrae el número de plazas del payload como entero
            int plazas = ((Number) payload.get("numPlazas")).intValue();
            // Extrae y limpia el propósito de la reserva del payload
            String proposito = ((String) payload.get("proposito")).trim();
            
            // Convierte la fecha String a LocalDate
            LocalDate fecha = LocalDate.parse(fechaStr);
            // Obtiene la fecha actual
            LocalDate hoy = LocalDate.now();
            
            // Valida que la fecha no sea anterior a hoy
            if (fecha.isBefore(hoy)) {
                // Retorna error si la fecha es anterior a hoy
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "No se puede reservar una actividad con fecha anterior a hoy"
                ));
            }
            
            // Busca el socio por DNI en el repositorio
            Socio socio = socioInscripcionRepo.findSocioByDni(dniSocio);
            // Valida que el socio exista
            if (socio == null) {
                // Retorna error si el socio no existe
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "El socio con DNI " + dniSocio + " no existe"
                ));
            }
            
            // Valida que el socio sea mayor de edad
            if (!esIndividuoMayorDeEdad(socio)) {
                // Retorna error si el socio es menor de edad
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "El socio debe ser mayor de edad para reservar una actividad"
                ));
            }
            
            // Busca la embarcación por matrícula en el repositorio
            Embarcacion embarcacion = embarcacionAlquilerReservaRepo.findEmbarcacionByMatricula(matricula);
            // Valida que la embarcación exista
            if (embarcacion == null) {
                // Retorna error si la embarcación no existe
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "La embarcación con matrícula " + matricula + " no existe"
                ));
            }
            
            // Valida que la embarcación tenga un patrón asignado
            if (embarcacion.getPatronId() == null || embarcacion.getPatronId().isEmpty()) {
                // Retorna error si no hay patrón asignado
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "La embarcación " + matricula + " no tiene patrón asignado"
                ));
            }
            
            // Valida que la embarcación esté disponible en la fecha solicitada
            if (!estaDisponibleEnFecha(matricula, fecha)) {
                // Retorna error si no está disponible
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "La embarcación no está disponible en la fecha " + fecha
                ));
            }
            
            // Calcula las plazas disponibles (total menos patrón)
            int plazasDisponibles = embarcacion.getPlazas() - 1;
            // Valida que haya suficientes plazas disponibles
            if (plazas > plazasDisponibles) {
                // Retorna error si no hay suficientes plazas
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Plazas insuficientes. Disponibles: " + plazasDisponibles + ", solicitadas: " + plazas
                ));
            }
            
            // Crea una nueva reserva
            Reserva reserva = new Reserva();
            // Asigna un ID único a la reserva
            reserva.setReservaId(generarIdReserva());
            // Asigna el DNI del socio a la reserva
            reserva.setDni(dniSocio);
            // Asigna la matrícula de la embarcación a la reserva
            reserva.setMatricula(matricula);
            // Asigna la fecha de la reserva
            reserva.setFecha(fecha);
            // Asigna el número de plazas de la reserva
            reserva.setPlazas(plazas);
            // Asigna el propósito de la reserva
            reserva.setProposito(proposito);
            // Calcula el precio total (40 euros por plaza)
            reserva.setPrecio(plazas * 40.0f);
            
            // Añade la reserva al repositorio
            embarcacionAlquilerReservaRepo.addReserva(reserva);
            
            // Retorna éxito con los detalles de la reserva creada
            return ResponseEntity.ok(Map.of(
                "success", true,
                "mensaje", "Reserva realizada exitosamente",
                "reservaId", reserva.getReservaId(),
                "precioTotal", reserva.getPrecio()
            ));
            
        } catch (Exception e) {
            // Imprime el error en la consola para debugging
            e.printStackTrace();
            // Retorna error genérico con el mensaje de excepción
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Error al procesar la reserva: " + e.getMessage()
            ));
        }
    }

    /**
     * Método privado que verifica si una embarcación está disponible en una fecha específica.
     * Comprueba tanto reservas como alquileres para determinar disponibilidad.
     * @param matricula Matrícula de la embarcación a verificar
     * @param fecha Fecha para la que se desea comprobar disponibilidad
     * @return true si la embarcación está disponible, false en caso contrario
     */
    private boolean estaDisponibleEnFecha(String matricula, LocalDate fecha) {
        // Obtiene todas las reservas del repositorio
        List<Reserva> reservas = embarcacionAlquilerReservaRepo.findAllReservas();
        // Verifica si existe una reserva para la embarcación en esa fecha exacta
        boolean hasReservaEnFecha = reservas.stream()
            .anyMatch(r -> r.getMatricula().equals(matricula) && r.getFecha().equals(fecha));
        
        // Si hay una reserva en esa fecha, la embarcación no está disponible
        if (hasReservaEnFecha) return false;
        
        // Obtiene todos los alquileres del repositorio
        List<Alquiler> alquileres = embarcacionAlquilerReservaRepo.findAllAlquileres();
        // Verifica si existe un alquiler que cubra la fecha solicitada
        boolean hasAlquilerEnFecha = alquileres.stream()
            .anyMatch(a -> a.getMatricula().equals(matricula) && 
                          a.getFechaInicio() != null && a.getFechaFin() != null &&
                          !fecha.isBefore(a.getFechaInicio()) && !fecha.isAfter(a.getFechaFin()));
        
        // Retorna false si hay alquiler en esa fecha, true si la embarcación está disponible
        return !hasAlquilerEnFecha;
    }

    /**
     * Método privado que verifica si un socio es mayor de edad.
     * @param socio Socio a verificar
     * @return true si el socio es mayor de 18 años, false en caso contrario
     */
    private boolean esIndividuoMayorDeEdad(Socio socio) {
        // Valida que el socio tenga una fecha de nacimiento
        if (socio.getFechaNacimiento() == null) {
            // Retorna false si no hay fecha de nacimiento
            return false;
        }
        
        // Calcula el período entre la fecha de nacimiento y hoy
        Period periodo = Period.between(socio.getFechaNacimiento(), LocalDate.now());
        // Retorna true si el socio tiene 18 años o más
        return periodo.getYears() >= 18;
    }

    /**
     * Método privado que genera un ID único para una nueva reserva.
     * Busca el primer hueco disponible en la secuencia de IDs.
     * @return ID único para la nueva reserva
     */
    private int generarIdReserva() {
        // Obtiene todas las reservas del repositorio
        List<Reserva> todasLasReservas = embarcacionAlquilerReservaRepo.findAllReservas();
        
        // Si no hay reservas, retorna 0 como primer ID
        if (todasLasReservas.isEmpty()) {
            return 0;
        }
        
        // Extrae todos los IDs existentes y los ordena
        int[] idsExistentes = todasLasReservas.stream()
            .mapToInt(Reserva::getReservaId)
            .sorted()
            .toArray();
        
        // Busca el primer hueco en la secuencia de IDs
        for (int i = 0; i <= idsExistentes.length; i++) {
            if (i < idsExistentes.length) {
                // Si el ID actual no es igual a i, entonces i es el primer hueco
                if (idsExistentes[i] != i) {
                    return i;
                }
            } else {
                // Si llegamos al final, retorna el siguiente ID disponible
                return i;
            }
        }
        
        // Por defecto, retorna 0
        return 0;
    }
}
