package gm1_3.es.uco.pw.practica1.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
import gm1_3.es.uco.pw.practica1.model.repository.AlquilerRepository;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador REST para gestión de alquileres de embarcaciones.
 * Implementa las 8 operaciones solicitadas con respuestas JSON.
 */
@RestController
@RequestMapping("/api/alquileres")
public class AlquileresApiController {

    private final AlquilerRepository alquilerRepo;
    private final EmbarcacionRepository embarcacionRepo;
    private final SocioRepository socioRepo;
    private final PatronRepository patronRepo;

    public AlquileresApiController(AlquilerRepository alquilerRepo, EmbarcacionRepository embarcacionRepo,
                                   SocioRepository socioRepo, PatronRepository patronRepo) {
        this.alquilerRepo = alquilerRepo;
        this.embarcacionRepo = embarcacionRepo;
        this.socioRepo = socioRepo;
        this.patronRepo = patronRepo;
    }

    /**
     * API 1: Obtener la lista completa de alquileres (GET)
     * Ejemplo: GET /api/alquileres
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Alquiler>> obtenerTodosLosAlquileres() {
        List<Alquiler> alquileres = alquilerRepo.findAllAlquileres();
        return new ResponseEntity<>(alquileres, HttpStatus.OK);
    }

    /**
     * API 2: Obtener la lista de alquileres futuros dada una fecha (GET)
     * Ejemplo: GET /api/alquileres/futuros?fecha=2024-12-15
     */
    @GetMapping(value = "/futuros", params = "fecha", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Alquiler>> obtenerAlquileresFuturos(@RequestParam String fecha) {
        LocalDate fechaReferencia = LocalDate.parse(fecha);
        List<Alquiler> alquileres = alquilerRepo.findAllAlquileres();
        
        List<Alquiler> alquileresFuturos = alquileres.stream()
            .filter(alq -> alq.getFechaInicio() != null && !alq.getFechaInicio().isBefore(fechaReferencia))
            .toList();
        
        return new ResponseEntity<>(alquileresFuturos, HttpStatus.OK);
    }

    /**
     * API 3: Obtener la información concreta de un alquiler dado su identificador (GET)
     * Ejemplo: GET /api/alquileres/1
     */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> obtenerAlquilerPorId(@PathVariable int id) {
        Alquiler alquiler = alquilerRepo.findAlquilerById(id);
        
        if (alquiler == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        return new ResponseEntity<>(alquiler, HttpStatus.OK);
    }

    /**
     * API 4: Obtener las embarcaciones disponibles dada una fecha de inicio y de fin (GET)
     * Ejemplo: GET /api/alquileres/disponibles?desde=2024-12-15&hasta=2024-12-20
     */
    @GetMapping(value = "/disponibles", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> obtenerEmbarcacionesDisponibles(@RequestParam String desde, @RequestParam String hasta) {
        LocalDate fechaInicio = LocalDate.parse(desde);
        LocalDate fechaFin = LocalDate.parse(hasta);
        
        if (fechaFin.isBefore(fechaInicio)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        List<Embarcacion> todasEmbarcaciones = embarcacionRepo.findAllEmbarcaciones();
        List<Alquiler> todosAlquileres = alquilerRepo.findAllAlquileres();
        
        List<Embarcacion> disponibles = todasEmbarcaciones.stream()
            .filter(emb -> {
                boolean estaAlquilada = todosAlquileres.stream()
                    .anyMatch(alq -> alq.getMatricula().equals(emb.getMatricula()) &&
                        !(fechaFin.isBefore(alq.getFechaInicio()) || fechaInicio.isAfter(alq.getFechaFin())));
                return !estaAlquilada;
            })
            .toList();
        
        return new ResponseEntity<>(disponibles, HttpStatus.OK);
    }

    /**
     * API 5: Crear un alquiler para una embarcación disponible (POST)
     * Ejemplo: POST /api/alquileres
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> crearAlquiler(@RequestBody Map<String, Object> payload) {
        String dniSocio = (String) payload.get("dniSocio");
        String matricula = (String) payload.get("matricula");
        String fechaInicio = (String) payload.get("fechaInicio");
        String fechaFin = (String) payload.get("fechaFin");
        Integer numPlazas = payload.get("numPlazas") != null ? ((Number) payload.get("numPlazas")).intValue() : null;
        
        // Validar campos requeridos
        if (dniSocio == null || matricula == null || fechaInicio == null || fechaFin == null || numPlazas == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Validar socio existe
        Socio socio = socioRepo.findSocioByDni(dniSocio);
        if (socio == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // Validar que tiene título de patrón
        if (!socio.isTituloPatron()) {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        
        // Validar embarcación existe
        Embarcacion embarcacion = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        if (embarcacion == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        LocalDate inicio = LocalDate.parse(fechaInicio);
        LocalDate fin = LocalDate.parse(fechaFin);
        
        // Validar fechas
        if (fin.isBefore(inicio) || inicio.isBefore(LocalDate.now())) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Validar disponibilidad
        List<Alquiler> alquileresExistentes = alquilerRepo.findAllAlquileres();
        boolean estaDisponible = alquileresExistentes.stream()
            .noneMatch(alq -> alq.getMatricula().equals(matricula) &&
                !(fin.isBefore(alq.getFechaInicio()) || inicio.isAfter(alq.getFechaFin())));
        
        if (!estaDisponible) {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        
        // Validar número de plazas
        if (numPlazas < 1 || numPlazas > embarcacion.getPlazas()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Calcular precio
        long dias = ChronoUnit.DAYS.between(inicio, fin) + 1;
        float precioTotal = numPlazas * dias * 20.0f;
        
        // Generar ID
        int nuevoId = alquileresExistentes.stream()
            .mapToInt(Alquiler::getAlquilerId)
            .max()
            .orElse(0) + 1;
        
        // Guardar patrón original
        String patronOriginalId = embarcacion.getPatronId();
        
        // Crear patrón si no existe
        if (!patronRepo.existsPatronByDni(dniSocio)) {
            patronRepo.createPatronSocio(socio);
        }
        
        // Actualizar patrón de embarcación
        embarcacionRepo.updatePatronEmbarcacion(matricula, dniSocio);
        
        // Crear alquiler
        Alquiler nuevoAlquiler = new Alquiler(nuevoId, socio.getInscripcionId(), matricula, 
                                              inicio, fin, numPlazas, precioTotal, patronOriginalId);
        alquilerRepo.addAlquiler(nuevoAlquiler);
        
        return new ResponseEntity<>(nuevoAlquiler, HttpStatus.CREATED);
    }

    /**
     * API 6: Vincular a un nuevo socio (no titular) a un alquiler futuro (PATCH)
     * Ejemplo: PATCH /api/alquileres/1/vincular-socio
     */
    @PatchMapping(value = "/{id}/vincular-socio", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> vincularSocioAAlquiler(@PathVariable int id, @RequestBody Map<String, Object> payload) {
        // Accept either { "dniSocio": "..." } or { "dni": "..." } from clients
        String dniSocio = payload.get("dniSocio") != null ? (String) payload.get("dniSocio") : (String) payload.get("dni");

        if (dniSocio == null || dniSocio.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Se requiere 'dniSocio' en el cuerpo JSON"));
        }
        
        Alquiler alquiler = alquilerRepo.findAlquilerById(id);
        if (alquiler == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // Solo alquileres futuros
        if (alquiler.getFechaInicio().isBefore(LocalDate.now())) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        Socio socio = socioRepo.findSocioByDni(dniSocio);
        if (socio == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // No puede ser el titular del grupo de inscripción que hizo la reserva
        if (socio.isEsTitular() && socio.getInscripcionId() == alquiler.getInscripcionId()) {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        
        // Validar no vinculado ya
        if (alquilerRepo.existeViajero(dniSocio, id)) {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        
        // Validar plazas disponibles
        Embarcacion embarcacion = embarcacionRepo.findEmbarcacionByMatricula(alquiler.getMatricula());
        int viajerosActuales = alquilerRepo.countViajerosEnAlquiler(id);
        if (viajerosActuales >= embarcacion.getPlazas()) {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        
        // Vincular socio en la tabla VIAJAN
        int filasInsertadas = alquilerRepo.addViajero(dniSocio, id);
        if (filasInsertadas <= 0) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "No se pudo añadir el viajero a la base de datos"));
        }

        // Actualizar plazas y precio en la tabla ALQUILER
        long dias = ChronoUnit.DAYS.between(alquiler.getFechaInicio(), alquiler.getFechaFin()) + 1;
        int nuevasPlazas = alquiler.getPlazas() + 1;
        float nuevoPrecio = nuevasPlazas * dias * 20.0f;

        alquiler.setPlazas(nuevasPlazas);
        alquiler.setPrecioTotal(nuevoPrecio);
        int filasUpdate = alquilerRepo.updateAlquiler(alquiler);
        if (filasUpdate <= 0) {
            // intento de revertir la inserción en VIAJAN
            alquilerRepo.removeViajero(dniSocio, id);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "No se pudo actualizar el alquiler después de añadir el viajero"));
        }

        return ResponseEntity.ok(alquiler);
    }

    /**
     * API 7: Desvincular a un socio (no titular) de un alquiler futuro (PATCH)
     * Ejemplo: PATCH /api/alquileres/1/desvincular-socio
     */
    @PatchMapping(value = "/{id}/desvincular-socio", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> desvincularSocioDelAlquiler(@PathVariable int id, @RequestBody Map<String, Object> payload) {
        // Accept either { "dniSocio": "..." } or { "dni": "..." }
        String dniSocio = payload.get("dniSocio") != null ? (String) payload.get("dniSocio") : (String) payload.get("dni");

        if (dniSocio == null || dniSocio.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Se requiere 'dniSocio' en el cuerpo JSON"));
        }
        
        Alquiler alquiler = alquilerRepo.findAlquilerById(id);
        if (alquiler == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // Solo alquileres futuros
        if (alquiler.getFechaInicio().isBefore(LocalDate.now())) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        Socio socio = socioRepo.findSocioByDni(dniSocio);
        if (socio == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // No puede ser el titular del grupo de inscripción que hizo la reserva
        if (socio.isEsTitular() && socio.getInscripcionId() == alquiler.getInscripcionId()) {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        
        // Validar que está vinculado
        if (!alquilerRepo.existeViajero(dniSocio, id)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // Desvincular socio de VIAJAN
        int filasBorradas = alquilerRepo.removeViajero(dniSocio, id);
        if (filasBorradas <= 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "El viajero no está vinculado a ese alquiler"));
        }

        // Actualizar plazas y precio en ALQUILER
        long dias = ChronoUnit.DAYS.between(alquiler.getFechaInicio(), alquiler.getFechaFin()) + 1;
        int nuevasPlazas = Math.max(0, alquiler.getPlazas() - 1);
        float nuevoPrecio = nuevasPlazas * dias * 20.0f;

        alquiler.setPlazas(nuevasPlazas);
        alquiler.setPrecioTotal(nuevoPrecio);
        int filasUpdate = alquilerRepo.updateAlquiler(alquiler);
        if (filasUpdate <= 0) {
            // intento de revertir la eliminación en VIAJAN (reinsertar)
            alquilerRepo.addViajero(dniSocio, id);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "No se pudo actualizar el alquiler después de eliminar el viajero"));
        }

        return ResponseEntity.ok(alquiler);
    }

    /**
     * API 8: Cancelar un alquiler que aún no se haya realizado (DELETE)
     * Ejemplo: DELETE /api/alquileres/1
     */
    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> cancelarAlquiler(@PathVariable int id) {
        Alquiler alquiler = alquilerRepo.findAlquilerById(id);
        
        if (alquiler == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // Solo alquileres futuros
        if (alquiler.getFechaInicio().isBefore(LocalDate.now())) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Restaurar patrón original
        String patronOriginal = alquiler.getPatronOriginalId();
        embarcacionRepo.updatePatronEmbarcacion(alquiler.getMatricula(), patronOriginal);
        
        // Eliminar alquiler
        alquilerRepo.deleteAlquiler(id);
        
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
