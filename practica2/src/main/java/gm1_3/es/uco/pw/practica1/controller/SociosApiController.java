/*
 * ================================================================================
 * ARCHIVO: SociosApiController.java
 * PROPÓSITO: Controlador REST API para gestión de socios e inscripciones
 * FUNCIONALIDAD: Implementa endpoints REST para operaciones CRUD sobre socios
 *                e inscripciones
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import gm1_3.es.uco.pw.practica1.model.domain.Inscripcion;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
import gm1_3.es.uco.pw.practica1.model.repository.InscripcionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador REST para gestionar socios e inscripciones.
 * Proporciona endpoints para operaciones GET y POST (Semana 1).
 */
@RestController
@RequestMapping("/api")
public class SociosApiController {

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    // ========================================================================
    // OPERACIONES SOBRE SOCIOS (GET y POST)
    // ========================================================================

    /**
     * Endpoint 1: Obtener todos los socios.
     * GET /api/socios
     * @return Lista de todos los socios en formato JSON
     */
    @GetMapping("/socios")
    public ResponseEntity<?> getAllSocios() {
        try {
            List<Socio> socios = socioRepository.findAllSocios();
            
            if (socios.isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("mensaje", "No hay socios registrados");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            return ResponseEntity.ok(socios);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al obtener los socios: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 2: Obtener un socio por DNI.
     * GET /api/socios/{dni}
     * @param dni DNI del socio a buscar
     * @return Socio encontrado o mensaje de error
     */
    @GetMapping("/socios/{dni}")
    public ResponseEntity<?> getSocioByDni(@PathVariable String dni) {
        try {
            Socio socio = socioRepository.findSocioByDni(dni);
            
            if (socio == null) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "No se encontró ningún socio con DNI: " + dni);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            return ResponseEntity.ok(socio);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al buscar el socio: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 3: Crear un nuevo socio CON inscripción automática.
     * POST /api/socios
     * 
     * RESTRICCIÓN ESPECIAL: Cuando se crea un socio, primero se crea una 
     * inscripción individual y después se asocia el socio a esa inscripción.
     * No se permiten socios sin inscripción.
     * 
     * @param requestBody Mapa con los datos del socio
     * @return Socio creado o mensaje de error
     */
    @PostMapping("/socios")
    public ResponseEntity<?> createSocio(@RequestBody Map<String, Object> requestBody) {
        try {
            // Validar que el DNI esté presente
            if (!requestBody.containsKey("dni") || requestBody.get("dni") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El DNI es obligatorio");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            String dni = requestBody.get("dni").toString();
            
            // Verificar si el socio ya existe
            Socio socioExistente = socioRepository.findSocioByDni(dni);
            if (socioExistente != null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Ya existe un socio con DNI: " + dni);
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
            }
            
            // PASO 1: Crear una inscripción individual primero
            Inscripcion nuevaInscripcion = new Inscripcion();
            
            // Generar un nuevo ID para la inscripción
            int nuevoInscripcionId = generarNuevoInscripcionId();
            nuevaInscripcion.setInscripcionId(nuevoInscripcionId);
            nuevaInscripcion.setTipo("individual");
            nuevaInscripcion.setCuota(100.0f); // Cuota por defecto para inscripción individual
            nuevaInscripcion.setFechaCreacion(LocalDate.now());
            
            // Insertar la inscripción
            int filasInscripcion = inscripcionRepository.addInscripcion(nuevaInscripcion);
            if (filasInscripcion == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al crear la inscripción para el socio");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            // PASO 2: Crear el socio y asociarlo a la inscripción recién creada
            Socio nuevoSocio = new Socio();
            nuevoSocio.setDni(dni);
            nuevoSocio.setNombre(requestBody.getOrDefault("nombre", "").toString());
            nuevoSocio.setApellidos(requestBody.getOrDefault("apellidos", "").toString());
            
            // Procesar fecha de nacimiento
            if (requestBody.containsKey("fechaNacimiento")) {
                nuevoSocio.setFechaNacimiento(LocalDate.parse(requestBody.get("fechaNacimiento").toString()));
            }
            
            nuevoSocio.setDireccion(requestBody.getOrDefault("direccion", "").toString());
            nuevoSocio.setFechaAlta(LocalDate.now());
            
            // Procesar título de patrón
            boolean tituloPatron = requestBody.containsKey("tituloPatron") 
                && Boolean.parseBoolean(requestBody.get("tituloPatron").toString());
            nuevoSocio.setTituloPatron(tituloPatron);
            
            // El socio es titular porque es una inscripción individual
            nuevoSocio.setEsTitular(true);
            
            // Asociar el socio a la inscripción recién creada
            nuevoSocio.setInscripcionId(nuevoInscripcionId);
            
            // Insertar el socio
            int filasSocio = socioRepository.addSocio(nuevoSocio);
            if (filasSocio == 0) {
                // Si falla la creación del socio, eliminar la inscripción
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al crear el socio");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Socio e inscripción creados exitosamente");
            response.put("socio", nuevoSocio);
            response.put("inscripcionId", nuevoInscripcionId);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al crear el socio: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 4: Crear un socio en una inscripción familiar existente.
     * POST /api/socios/familiar
     * 
     * @param requestBody Mapa con los datos del socio y el inscripcionId
     * @return Socio creado o mensaje de error
     */
    @PostMapping("/socios/familiar")
    public ResponseEntity<?> createSocioFamiliar(@RequestBody Map<String, Object> requestBody) {
        try {
            // Validar datos obligatorios
            if (!requestBody.containsKey("dni") || requestBody.get("dni") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El DNI es obligatorio");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!requestBody.containsKey("inscripcionId") || requestBody.get("inscripcionId") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El ID de inscripción es obligatorio");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            String dni = requestBody.get("dni").toString();
            int inscripcionId = Integer.parseInt(requestBody.get("inscripcionId").toString());
            
            // Verificar si el socio ya existe
            Socio socioExistente = socioRepository.findSocioByDni(dni);
            if (socioExistente != null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Ya existe un socio con DNI: " + dni);
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
            }
            
            // Verificar que la inscripción existe
            Inscripcion inscripcion = inscripcionRepository.findInscripcionById(inscripcionId);
            if (inscripcion == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No existe la inscripción con ID: " + inscripcionId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que la inscripción es de tipo familiar
            if (!"familiar".equals(inscripcion.getTipo())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "La inscripción debe ser de tipo familiar. La inscripción " + inscripcionId + " es de tipo: " + inscripcion.getTipo());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Crear el nuevo socio
            Socio nuevoSocio = new Socio();
            nuevoSocio.setDni(dni);
            nuevoSocio.setNombre(requestBody.getOrDefault("nombre", "").toString());
            nuevoSocio.setApellidos(requestBody.getOrDefault("apellidos", "").toString());
            
            // Procesar fecha de nacimiento
            if (requestBody.containsKey("fechaNacimiento")) {
                nuevoSocio.setFechaNacimiento(LocalDate.parse(requestBody.get("fechaNacimiento").toString()));
            }
            
            nuevoSocio.setDireccion(requestBody.getOrDefault("direccion", "").toString());
            nuevoSocio.setFechaAlta(LocalDate.now());
            
            // Procesar título de patrón
            boolean tituloPatron = requestBody.containsKey("tituloPatron") 
                && Boolean.parseBoolean(requestBody.get("tituloPatron").toString());
            nuevoSocio.setTituloPatron(tituloPatron);
            
            // No es titular porque se une a una inscripción familiar existente
            nuevoSocio.setEsTitular(false);
            
            // Asociar a la inscripción familiar
            nuevoSocio.setInscripcionId(inscripcionId);
            
            // Insertar el socio
            int filas = socioRepository.addSocio(nuevoSocio);
            if (filas == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al crear el socio familiar");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Socio familiar creado exitosamente");
            response.put("socio", nuevoSocio);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (NumberFormatException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "El ID de inscripción debe ser un número válido");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al crear el socio familiar: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // ========================================================================
    // OPERACIONES SOBRE INSCRIPCIONES (GET y POST)
    // ========================================================================

    /**
     * Endpoint 5: Obtener lista de inscripciones individuales.
     * GET /api/inscripciones/individuales
     * @return Lista de inscripciones individuales
     */
    @GetMapping("/inscripciones/individuales")
    public ResponseEntity<?> getInscripcionesIndividuales() {
        try {
            List<Inscripcion> todasInscripciones = inscripcionRepository.findAllInscripciones();
            
            // Filtrar solo las inscripciones de tipo individual
            List<Inscripcion> individuales = todasInscripciones.stream()
                .filter(insc -> "individual".equals(insc.getTipo()))
                .collect(Collectors.toList());
            
            if (individuales.isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("mensaje", "No hay inscripciones individuales registradas");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            return ResponseEntity.ok(individuales);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al obtener las inscripciones individuales: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 6: Obtener lista de inscripciones familiares.
     * GET /api/inscripciones/familiares
     * @return Lista de inscripciones familiares
     */
    @GetMapping("/inscripciones/familiares")
    public ResponseEntity<?> getInscripcionesFamiliares() {
        try {
            List<Inscripcion> todasInscripciones = inscripcionRepository.findAllInscripciones();
            
            // Filtrar solo las inscripciones de tipo familiar
            List<Inscripcion> familiares = todasInscripciones.stream()
                .filter(insc -> "familiar".equals(insc.getTipo()))
                .collect(Collectors.toList());
            
            if (familiares.isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("mensaje", "No hay inscripciones familiares registradas");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            return ResponseEntity.ok(familiares);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al obtener las inscripciones familiares: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 7: Obtener inscripción por DNI del titular.
     * GET /api/inscripciones/titular/{dni}
     * @param dni DNI del socio titular
     * @return Inscripción del titular o mensaje de error
     */
    @GetMapping("/inscripciones/titular/{dni}")
    public ResponseEntity<?> getInscripcionByTitularDni(@PathVariable String dni) {
        try {
            // Buscar el socio por DNI
            Socio socio = socioRepository.findSocioByDni(dni);
            
            if (socio == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio con DNI: " + dni);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que el socio es titular
            if (!socio.isEsTitular()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El socio con DNI " + dni + " no es titular de ninguna inscripción");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Buscar la inscripción
            Inscripcion inscripcion = inscripcionRepository.findInscripcionById(socio.getInscripcionId());
            
            if (inscripcion == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró la inscripción del socio");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Crear respuesta con información completa
            Map<String, Object> response = new HashMap<>();
            response.put("inscripcion", inscripcion);
            response.put("titular", socio);
            
            // Obtener los miembros de la inscripción
            List<Socio> miembros = socioRepository.findSociosByInscripcion(inscripcion.getInscripcionId());
            response.put("miembros", miembros);
            response.put("numeroMiembros", miembros.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al buscar la inscripción: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 8: Crear una inscripción para un socio titular.
     * POST /api/inscripciones
     * 
     * RESTRICCIÓN ESPECIAL: Se asocia un DNI a la nueva inscripción,
     * se crea la inscripción, y luego se rellenan los datos del socio
     * que se va a asociar.
     * 
     * @param requestBody Mapa con los datos de la inscripción y del socio titular
     * @return Inscripción y socio creados o mensaje de error
     */
    @PostMapping("/inscripciones")
    public ResponseEntity<?> createInscripcion(@RequestBody Map<String, Object> requestBody) {
        try {
            // Validar que el DNI del titular esté presente
            if (!requestBody.containsKey("dniTitular") || requestBody.get("dniTitular") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El DNI del titular es obligatorio");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            String dniTitular = requestBody.get("dniTitular").toString();
            
            // Verificar si el socio ya existe
            Socio socioExistente = socioRepository.findSocioByDni(dniTitular);
            if (socioExistente != null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Ya existe un socio con DNI: " + dniTitular);
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
            }
            
            // PASO 1: Crear la inscripción con el DNI asociado
            Inscripcion nuevaInscripcion = new Inscripcion();
            
            // Generar un nuevo ID para la inscripción
            int nuevoInscripcionId = generarNuevoInscripcionId();
            nuevaInscripcion.setInscripcionId(nuevoInscripcionId);
            
            // Determinar el tipo de inscripción (por defecto individual)
            String tipo = requestBody.getOrDefault("tipo", "individual").toString();
            nuevaInscripcion.setTipo(tipo);
            
            // Establecer la cuota según el tipo
            float cuota = 100.0f; // Cuota por defecto individual
            if ("familiar".equals(tipo)) {
                cuota = 150.0f; // Cuota para familiar
            }
            if (requestBody.containsKey("cuota")) {
                cuota = Float.parseFloat(requestBody.get("cuota").toString());
            }
            nuevaInscripcion.setCuota(cuota);
            nuevaInscripcion.setFechaCreacion(LocalDate.now());
            
            // Insertar la inscripción
            int filasInscripcion = inscripcionRepository.addInscripcion(nuevaInscripcion);
            if (filasInscripcion == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al crear la inscripción");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            // PASO 2: Rellenar los datos del socio titular y asociarlo a la inscripción
            Socio nuevoSocio = new Socio();
            nuevoSocio.setDni(dniTitular);
            
            // Obtener datos del socio desde el requestBody
            if (requestBody.containsKey("socio") && requestBody.get("socio") instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> datosSocio = (Map<String, Object>) requestBody.get("socio");
                
                nuevoSocio.setNombre(datosSocio.getOrDefault("nombre", "").toString());
                nuevoSocio.setApellidos(datosSocio.getOrDefault("apellidos", "").toString());
                
                if (datosSocio.containsKey("fechaNacimiento")) {
                    nuevoSocio.setFechaNacimiento(LocalDate.parse(datosSocio.get("fechaNacimiento").toString()));
                }
                
                nuevoSocio.setDireccion(datosSocio.getOrDefault("direccion", "").toString());
                
                boolean tituloPatron = datosSocio.containsKey("tituloPatron") 
                    && Boolean.parseBoolean(datosSocio.get("tituloPatron").toString());
                nuevoSocio.setTituloPatron(tituloPatron);
            } else {
                // Si no se proporciona objeto socio, usar valores por defecto o del nivel superior
                nuevoSocio.setNombre(requestBody.getOrDefault("nombre", "").toString());
                nuevoSocio.setApellidos(requestBody.getOrDefault("apellidos", "").toString());
                
                if (requestBody.containsKey("fechaNacimiento")) {
                    nuevoSocio.setFechaNacimiento(LocalDate.parse(requestBody.get("fechaNacimiento").toString()));
                }
                
                nuevoSocio.setDireccion(requestBody.getOrDefault("direccion", "").toString());
                
                boolean tituloPatron = requestBody.containsKey("tituloPatron") 
                    && Boolean.parseBoolean(requestBody.get("tituloPatron").toString());
                nuevoSocio.setTituloPatron(tituloPatron);
            }
            
            nuevoSocio.setFechaAlta(LocalDate.now());
            nuevoSocio.setEsTitular(true); // Es el titular de la inscripción
            nuevoSocio.setInscripcionId(nuevoInscripcionId);
            
            // Insertar el socio titular
            int filasSocio = socioRepository.addSocio(nuevoSocio);
            if (filasSocio == 0) {
                // Si falla la creación del socio, eliminar la inscripción
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al crear el socio titular");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Inscripción y socio titular creados exitosamente");
            response.put("inscripcion", nuevaInscripcion);
            response.put("socioTitular", nuevoSocio);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al crear la inscripción: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // ========================================================================
    // MÉTODOS AUXILIARES
    // ========================================================================

    /**
     * Genera un nuevo ID único para inscripciones.
     * Busca el máximo ID existente y le suma 1.
     * @return Nuevo ID de inscripción
     */
    private int generarNuevoInscripcionId() {
        List<Inscripcion> inscripciones = inscripcionRepository.findAllInscripciones();
        if (inscripciones.isEmpty()) {
            return 1;
        }
        return inscripciones.stream()
            .mapToInt(Inscripcion::getInscripcionId)
            .max()
            .orElse(0) + 1;
    }
}
