package gm1_3.es.uco.pw.practica1.controller;

import java.time.LocalDate;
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
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.domain.Reserva;
import gm1_3.es.uco.pw.practica1.model.repository.AlquilerRepository;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;
import gm1_3.es.uco.pw.practica1.model.repository.ReservaRepository;

/**
 * Controlador REST para gestión de embarcaciones.
 * Implementa operaciones CRUD con respuestas JSON siguiendo el patrón de AlquileresApiController.
 */
@RestController
@RequestMapping("/api/embarcaciones")
public class EmbarcacionesApiController {

    private final EmbarcacionRepository embarcacionRepo;
    private final PatronRepository patronRepo;
    private final AlquilerRepository alquilerRepo;
    private final ReservaRepository reservaRepo;

    public EmbarcacionesApiController(EmbarcacionRepository embarcacionRepo, PatronRepository patronRepo,
                                     AlquilerRepository alquilerRepo, ReservaRepository reservaRepo) {
        this.embarcacionRepo = embarcacionRepo;
        this.patronRepo = patronRepo;
        this.alquilerRepo = alquilerRepo;
        this.reservaRepo = reservaRepo;
    }

    /**
     * API 1: Obtener la lista completa de embarcaciones (GET)
     * Ejemplo: GET /api/embarcaciones
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Embarcacion>> obtenerTodasLasEmbarcaciones() {
        List<Embarcacion> embarcaciones = embarcacionRepo.findAllEmbarcaciones();
        return new ResponseEntity<>(embarcaciones, HttpStatus.OK);
    }

    /**
     * API 2: Obtener la información concreta de una embarcación dada su matrícula (GET)
     * Ejemplo: GET /api/embarcaciones/ABC123
     */
    @GetMapping(value = "/{matricula}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> obtenerEmbarcacionPorMatricula(@PathVariable String matricula) {
        Embarcacion embarcacion = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        
        if (embarcacion == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        return new ResponseEntity<>(embarcacion, HttpStatus.OK);
    }

    /**
     * API 3: Buscar embarcaciones disponibles entre dos fechas (GET)
     * Ejemplo: GET /api/embarcaciones/disponibles?desde=2024-12-15&hasta=2024-12-20
     */
    @GetMapping(value = "/disponibles", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> buscarEmbarcacionesDisponibles(@RequestParam String desde, @RequestParam String hasta) {
        LocalDate fechaInicio = LocalDate.parse(desde);
        LocalDate fechaFin = LocalDate.parse(hasta);
        
        // Validar que las fechas sean coherentes
        if (fechaFin.isBefore(fechaInicio)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        List<Embarcacion> todasEmbarcaciones = embarcacionRepo.findAllEmbarcaciones();
        List<Alquiler> todosAlquileres = alquilerRepo.findAllAlquileres();
        List<Reserva> todasReservas = reservaRepo.findAllReservas();
        
        // Filtrar embarcaciones disponibles en el rango de fechas
        List<Embarcacion> disponibles = todasEmbarcaciones.stream()
            .filter(emb -> {
                // Verificar que no esté alquilada en ninguno de los días del rango
                boolean tieneAlquiler = todosAlquileres.stream()
                    .anyMatch(alq -> alq.getMatricula().equals(emb.getMatricula()) &&
                        !(fechaFin.isBefore(alq.getFechaInicio()) || fechaInicio.isAfter(alq.getFechaFin())));
                
                if (tieneAlquiler) return false;
                
                // Verificar que no esté reservada en ninguno de los días del rango
                boolean tieneReserva = todasReservas.stream()
                    .anyMatch(res -> res.getMatricula().equals(emb.getMatricula()) &&
                        !res.getFecha().isBefore(fechaInicio) && !res.getFecha().isAfter(fechaFin));
                
                return !tieneReserva;
            })
            .toList();
        
        return new ResponseEntity<>(disponibles, HttpStatus.OK);
    }

    /**
     * API 4: Consultar embarcaciones por tipo (GET)
     * Ejemplo: GET /api/embarcaciones/tipo/velero
     */
    @GetMapping(value = "/tipo/{tipo}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Embarcacion>> consultarEmbarcacionesPorTipo(@PathVariable String tipo) {
        List<Embarcacion> todasEmbarcaciones = embarcacionRepo.findAllEmbarcaciones();
        
        List<Embarcacion> embarcacionesPorTipo = todasEmbarcaciones.stream()
            .filter(emb -> tipo.equalsIgnoreCase(emb.getTipo()))
            .toList();
        
        return new ResponseEntity<>(embarcacionesPorTipo, HttpStatus.OK);
    }

    /**
     * API 5: Dar de alta una nueva embarcación (POST)
     * Ejemplo: POST /api/embarcaciones
     * Body: {"matricula": "ABC123", "nombre": "Neptuno", "tipo": "velero", "plazas": 8, "eslora": 12.5, "manga": 4.2, "calado": 2.1}
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> crearEmbarcacion(@RequestBody Map<String, Object> payload) {
        String matricula = (String) payload.get("matricula");
        String nombre = (String) payload.get("nombre");
        String tipo = (String) payload.get("tipo");
        Integer plazas = payload.get("plazas") != null ? ((Number) payload.get("plazas")).intValue() : null;
        
        // Medidas pueden venir como Double o Integer
        Float eslora = payload.get("eslora") != null ? ((Number) payload.get("eslora")).floatValue() : null;
        Float manga = payload.get("manga") != null ? ((Number) payload.get("manga")).floatValue() : null;
        Float calado = payload.get("calado") != null ? ((Number) payload.get("calado")).floatValue() : null;
        
        // Validar campos requeridos
        if (matricula == null || nombre == null || tipo == null || plazas == null || 
            eslora == null || manga == null || calado == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Validar que no exista otra embarcación con la misma matrícula
        Embarcacion existente = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        if (existente != null) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        
        // Validar que no exista otra embarcación con el mismo nombre
        boolean nombreExiste = embarcacionRepo.findAllEmbarcaciones().stream()
            .anyMatch(e -> e.getNombre().equalsIgnoreCase(nombre));
        if (nombreExiste) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        
        // Validar valores positivos
        if (plazas < 1 || eslora <= 0 || manga <= 0 || calado <= 0) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Crear embarcación
        Embarcacion nuevaEmbarcacion = new Embarcacion();
        nuevaEmbarcacion.setMatricula(matricula);
        nuevaEmbarcacion.setNombre(nombre);
        nuevaEmbarcacion.setTipo(tipo);
        nuevaEmbarcacion.setPlazas(plazas);
        nuevaEmbarcacion.setEslora(eslora);
        nuevaEmbarcacion.setManga(manga);
        nuevaEmbarcacion.setCalado(calado);
        
        // Buscar patrón disponible y asignarlo automáticamente
        Patron patronDisponible = patronRepo.findAvailablePatron();
        if (patronDisponible != null) {
            nuevaEmbarcacion.setPatronId(patronDisponible.getDniPatron());
        }
        
        embarcacionRepo.addEmbarcacion(nuevaEmbarcacion);
        
        return new ResponseEntity<>(nuevaEmbarcacion, HttpStatus.CREATED);
    }

    /**
     * API 6: Actualizar los campos de información de una embarcación, excepto la matrícula (PATCH)
     * Ejemplo: PATCH /api/embarcaciones/ABC123
     * Body: {"nombre": "Neptuno II", "tipo": "velero", "plazas": 10, "eslora": 13.0, "manga": 4.5, "calado": 2.2}
     */
    @PatchMapping(value = "/{matricula}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> actualizarEmbarcacion(@PathVariable String matricula, @RequestBody Map<String, Object> payload) {
        // Validar que la embarcación existe
        Embarcacion embarcacionExistente = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        if (embarcacionExistente == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        try {
            // Actualizar solo los campos proporcionados
            if (payload.containsKey("nombre")) {
                String nuevoNombre = (String) payload.get("nombre");
                // Validar que el nuevo nombre no esté en uso por otra embarcación
                boolean nombreExiste = embarcacionRepo.findAllEmbarcaciones().stream()
                    .anyMatch(e -> !e.getMatricula().equals(matricula) && e.getNombre().equalsIgnoreCase(nuevoNombre));
                if (nombreExiste) {
                    return new ResponseEntity<>(HttpStatus.CONFLICT);
                }
                embarcacionExistente.setNombre(nuevoNombre);
            }
            if (payload.containsKey("tipo")) {
                embarcacionExistente.setTipo((String) payload.get("tipo"));
            }
            if (payload.containsKey("plazas")) {
                Integer plazas = ((Number) payload.get("plazas")).intValue();
                if (plazas < 1) {
                    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                }
                embarcacionExistente.setPlazas(plazas);
            }
            if (payload.containsKey("eslora")) {
                Float eslora = ((Number) payload.get("eslora")).floatValue();
                if (eslora <= 0) {
                    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                }
                embarcacionExistente.setEslora(eslora);
            }
            if (payload.containsKey("manga")) {
                Float manga = ((Number) payload.get("manga")).floatValue();
                if (manga <= 0) {
                    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                }
                embarcacionExistente.setManga(manga);
            }
            if (payload.containsKey("calado")) {
                Float calado = ((Number) payload.get("calado")).floatValue();
                if (calado <= 0) {
                    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                }
                embarcacionExistente.setCalado(calado);
            }
            
            embarcacionRepo.updateEmbarcacion(embarcacionExistente);
            
            return new ResponseEntity<>(embarcacionExistente, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * API 7: Vincular un patrón a una embarcación (PATCH)
     * Ejemplo: PATCH /api/embarcaciones/ABC123/patron
     * Body: {"dniPatron": "12345678A"}
     */
    @PatchMapping(value = "/{matricula}/patron", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> asignarPatron(@PathVariable String matricula, @RequestBody Map<String, Object> payload) {
        String dniPatron = (String) payload.get("dniPatron");
        
        if (dniPatron == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Validar que la embarcación existe
        Embarcacion embarcacion = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        if (embarcacion == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // Validar que el patrón existe
        Patron patron = patronRepo.findByDniPatron(dniPatron);
        if (patron == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // Validar que el patrón no esté asignado a otra embarcación
        Embarcacion embarcacionActual = embarcacionRepo.findEmbarcacionByPatron(dniPatron);
        if (embarcacionActual != null && !embarcacionActual.getMatricula().equals(matricula)) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        
        // Asignar patrón
        embarcacionRepo.updatePatronEmbarcacion(matricula, dniPatron);
        
        // Obtener embarcación actualizada
        embarcacion = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        
        return new ResponseEntity<>(embarcacion, HttpStatus.OK);
    }

    /**
     * API 8: Desvincular un patrón de una embarcación (PATCH)
     * Ejemplo: PATCH /api/embarcaciones/ABC123/patron/desvincular
     */
    @PatchMapping(value = "/{matricula}/patron/desvincular", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> desvincularPatron(@PathVariable String matricula) {
        // Validar que la embarcación existe
        Embarcacion embarcacion = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        if (embarcacion == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // Desvincular patrón (asignar null)
        embarcacionRepo.updatePatronEmbarcacion(matricula, null);
        
        // Obtener embarcación actualizada
        embarcacion = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        
        return new ResponseEntity<>(embarcacion, HttpStatus.OK);
    }

    /**
     * API 9: Eliminar una embarcación si no está vinculada a ningún alquiler o reserva (DELETE)
     * Ejemplo: DELETE /api/embarcaciones/ABC123
     */
    @DeleteMapping(value = "/{matricula}")
    public ResponseEntity<Void> eliminarEmbarcacion(@PathVariable String matricula) {
        Embarcacion embarcacion = embarcacionRepo.findEmbarcacionByMatricula(matricula);
        
        if (embarcacion == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        List<Alquiler> alquileres = alquilerRepo.findAllAlquileres().stream()
            .filter(alq -> alq.getMatricula().equals(matricula))
            .toList();
        
        if (!alquileres.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        
        List<Reserva> reservas = reservaRepo.findAllReservas().stream()
            .filter(res -> res.getMatricula().equals(matricula))
            .toList();
        
        if (!reservas.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        
        // Eliminar embarcación
        embarcacionRepo.deleteEmbarcacion(matricula);
        
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
