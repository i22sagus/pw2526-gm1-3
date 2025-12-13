/*
 * ================================================================================
 * ARCHIVO: PatronesApiController.java
 * PROPÓSITO: Controlador REST para gestión de patrones
 * FUNCIONALIDAD: Implementa operaciones CRUD para patrones con respuestas JSON
 * ================================================================================
 */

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
import org.springframework.web.bind.annotation.RestController;

import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionRepository;

/**
 * Controlador REST para gestión de patrones.
 * Implementa operaciones CRUD con respuestas JSON.
 */
@RestController
@RequestMapping("/api/patrones")
public class PatronesApiController {

    private final PatronRepository patronRepo;
    private final EmbarcacionRepository embarcacionRepo;

    public PatronesApiController(PatronRepository patronRepo, EmbarcacionRepository embarcacionRepo) {
        this.patronRepo = patronRepo;
        this.embarcacionRepo = embarcacionRepo;
    }

    /**
     * API 1: Obtener la lista completa de patrones (GET)
     * Ejemplo: GET /api/patrones
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Patron>> obtenerTodosLosPatrones() {
        List<Patron> patrones = patronRepo.findAll();
        return new ResponseEntity<>(patrones, HttpStatus.OK);
    }

    /**
     * API 2: Obtener la información concreta de un patrón dado su DNI (GET)
     * Ejemplo: GET /api/patrones/12345678A
     */
    @GetMapping(value = "/{dniPatron}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> obtenerPatronPorDni(@PathVariable String dniPatron) {
        Patron patron = patronRepo.findByDniPatron(dniPatron);
        
        if (patron == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        return new ResponseEntity<>(patron, HttpStatus.OK);
    }

    /**
     * API 3: Obtener patrones disponibles (sin embarcación asignada) (GET)
     * Ejemplo: GET /api/patrones/disponibles
     */
    @GetMapping(value = "/disponibles", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Patron>> obtenerPatronesDisponibles() {
        List<Patron> patronesDisponibles = patronRepo.findAvailablePatrones();
        return new ResponseEntity<>(patronesDisponibles, HttpStatus.OK);
    }

    /**
     * API 4: Crear un nuevo patrón sin asociarle embarcación (POST)
     * Ejemplo: POST /api/patrones
     * Body: {"dniPatron": "12345678A", "nombre": "Juan", "apellidos": "García", 
     *        "fechaNacimiento": "1985-03-15", "fechaTitulo": "2010-06-20", "tipo": "empleado"}
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> crearPatron(@RequestBody Map<String, Object> payload) {
        String dniPatron = (String) payload.get("dniPatron");
        String nombre = (String) payload.get("nombre");
        String apellidos = (String) payload.get("apellidos");
        String fechaNacimientoStr = (String) payload.get("fechaNacimiento");
        String fechaTituloStr = (String) payload.get("fechaTitulo");
        String tipo = (String) payload.get("tipo");
        
        // Validar campos requeridos
        if (dniPatron == null || nombre == null || apellidos == null || 
            fechaNacimientoStr == null || fechaTituloStr == null || tipo == null) {
            return new ResponseEntity<>(Map.of("error", "Todos los campos son requeridos"), HttpStatus.BAD_REQUEST);
        }
        
        // Validar que el patrón no exista
        if (patronRepo.existsPatronByDni(dniPatron)) {
            return new ResponseEntity<>(Map.of("error", "Ya existe un patrón con el DNI: " + dniPatron), HttpStatus.CONFLICT);
        }
        
        // Validar el tipo
        if (!tipo.equalsIgnoreCase("empleado") && !tipo.equalsIgnoreCase("socio")) {
            return new ResponseEntity<>(Map.of("error", "El tipo debe ser 'empleado' o 'socio'"), HttpStatus.BAD_REQUEST);
        }
        
        try {
            LocalDate fechaNacimiento = LocalDate.parse(fechaNacimientoStr);
            LocalDate fechaTitulo = LocalDate.parse(fechaTituloStr);
            
            // Validar que la fecha de título sea posterior a la de nacimiento
            if (fechaTitulo.isBefore(fechaNacimiento)) {
                return new ResponseEntity<>(Map.of("error", "La fecha del título debe ser posterior a la fecha de nacimiento"), HttpStatus.BAD_REQUEST);
            }
            
            // Crear patrón
            Patron nuevoPatron = new Patron();
            nuevoPatron.setDniPatron(dniPatron);
            nuevoPatron.setNombre(nombre);
            nuevoPatron.setApellidos(apellidos);
            nuevoPatron.setFechaNacimiento(fechaNacimiento);
            nuevoPatron.setFechaTitulo(fechaTitulo);
            nuevoPatron.setTipo(tipo);
            
            patronRepo.addPatron(nuevoPatron);
            
            return new ResponseEntity<>(nuevoPatron, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Error al procesar las fechas: " + e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * API 5: Actualizar los campos de información de un patrón, excepto el DNI (PATCH)
     * Ejemplo: PATCH /api/patrones/12345678A
     * Body: {"nombre": "Juan Carlos", "apellidos": "García López", 
     *        "fechaNacimiento": "1985-03-15", "fechaTitulo": "2010-06-20", "tipo": "empleado"}
     */
    @PatchMapping(value = "/{dniPatron}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> actualizarPatron(@PathVariable String dniPatron, @RequestBody Map<String, Object> payload) {
        // Validar que el patrón existe
        Patron patronExistente = patronRepo.findByDniPatron(dniPatron);
        if (patronExistente == null) {
            return new ResponseEntity<>(Map.of("error", "No se encontró el patrón con DNI: " + dniPatron), HttpStatus.NOT_FOUND);
        }
        
        try {
            // Actualizar solo los campos proporcionados
            if (payload.containsKey("nombre")) {
                patronExistente.setNombre((String) payload.get("nombre"));
            }
            if (payload.containsKey("apellidos")) {
                patronExistente.setApellidos((String) payload.get("apellidos"));
            }
            if (payload.containsKey("fechaNacimiento")) {
                LocalDate fechaNacimiento = LocalDate.parse((String) payload.get("fechaNacimiento"));
                patronExistente.setFechaNacimiento(fechaNacimiento);
            }
            if (payload.containsKey("fechaTitulo")) {
                LocalDate fechaTitulo = LocalDate.parse((String) payload.get("fechaTitulo"));
                patronExistente.setFechaTitulo(fechaTitulo);
            }
            if (payload.containsKey("tipo")) {
                String tipo = (String) payload.get("tipo");
                if (!tipo.equalsIgnoreCase("empleado") && !tipo.equalsIgnoreCase("socio")) {
                    return new ResponseEntity<>(Map.of("error", "El tipo debe ser 'empleado' o 'socio'"), HttpStatus.BAD_REQUEST);
                }
                patronExistente.setTipo(tipo);
            }
            
            // Validar que la fecha de título sea posterior a la de nacimiento si ambas existen
            if (patronExistente.getFechaTitulo() != null && patronExistente.getFechaNacimiento() != null) {
                if (patronExistente.getFechaTitulo().isBefore(patronExistente.getFechaNacimiento())) {
                    return new ResponseEntity<>(Map.of("error", "La fecha del título debe ser posterior a la fecha de nacimiento"), HttpStatus.BAD_REQUEST);
                }
            }
            
            patronRepo.updatePatron(patronExistente);
            
            return new ResponseEntity<>(patronExistente, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Error al actualizar: " + e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * API 6: Eliminar a un patrón si no está vinculado con ninguna embarcación (DELETE)
     * Ejemplo: DELETE /api/patrones/12345678A
     */
    @DeleteMapping(value = "/{dniPatron}")
    public ResponseEntity<?> eliminarPatron(@PathVariable String dniPatron) {
        // Validar que el patrón existe
        Patron patron = patronRepo.findByDniPatron(dniPatron);
        if (patron == null) {
            return new ResponseEntity<>(Map.of("error", "No se encontró el patrón con DNI: " + dniPatron), HttpStatus.NOT_FOUND);
        }
        
        // Verificar que el patrón no esté vinculado a ninguna embarcación
        Embarcacion embarcacionAsociada = embarcacionRepo.findEmbarcacionByPatron(dniPatron);
        if (embarcacionAsociada != null) {
            return new ResponseEntity<>(Map.of("error", "No se puede eliminar el patrón porque está asignado a la embarcación: " + embarcacionAsociada.getMatricula()), HttpStatus.CONFLICT);
        }
        
        // Eliminar patrón
        patronRepo.deletePatron(dniPatron);
        
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
