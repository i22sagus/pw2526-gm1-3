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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
            
            // Validar fecha de nacimiento si se proporciona
            LocalDate fechaNacimiento = null;
            if (requestBody.containsKey("fechaNacimiento")) {
                try {
                    fechaNacimiento = LocalDate.parse(requestBody.get("fechaNacimiento").toString());
                    // Validar que sea mayor de edad para inscripción individual
                    if (!esMayorDeEdad(fechaNacimiento)) {
                        Map<String, String> error = new HashMap<>();
                        error.put("error", "El socio debe ser mayor de edad (18 años) para inscripción individual");
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
                    }
                } catch (Exception e) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Formato de fecha de nacimiento inválido. Use formato YYYY-MM-DD");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
                }
            }
            
            // PASO 1: Crear una inscripción individual primero
            Inscripcion nuevaInscripcion = new Inscripcion();
            
            // Generar un nuevo ID para la inscripción
            int nuevoInscripcionId = generarNuevoInscripcionId();
            nuevaInscripcion.setInscripcionId(nuevoInscripcionId);
            nuevaInscripcion.setTipo("individual");
            nuevaInscripcion.setCuota(300.0f); // Cuota fija para inscripción individual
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
            
            // Asignar fecha de nacimiento ya validada
            if (fechaNacimiento != null) {
                nuevoSocio.setFechaNacimiento(fechaNacimiento);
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
     * @param requestBody Mapa con los datos del socio y el DNI del titular o inscripcionId
     * @return Socio creado o mensaje de error
     */
    @PostMapping("/socios/familiar")
    public ResponseEntity<?> createSocioFamiliar(@RequestBody Map<String, Object> requestBody) {
        try {
            // Validar datos obligatorios
            if (!requestBody.containsKey("dni") || requestBody.get("dni") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El DNI del nuevo socio es obligatorio");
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
            
            // Determinar el ID de inscripción
            int inscripcionId;
            
            // Si se proporciona el DNI del titular, buscar su inscripción
            if (requestBody.containsKey("dniTitular") && requestBody.get("dniTitular") != null) {
                String dniTitular = requestBody.get("dniTitular").toString();
                
                // Buscar el socio titular
                Socio titular = socioRepository.findSocioByDni(dniTitular);
                if (titular == null) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "No existe un socio con DNI del titular: " + dniTitular);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
                }
                
                // Verificar que es titular
                if (!titular.isEsTitular()) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "El socio con DNI " + dniTitular + " no es titular de una inscripción");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
                }
                
                inscripcionId = titular.getInscripcionId();
            } 
            // Si no se proporciona dniTitular, entonces el inscripcionId es obligatorio
            else if (requestBody.containsKey("inscripcionId") && requestBody.get("inscripcionId") != null) {
                inscripcionId = Integer.parseInt(requestBody.get("inscripcionId").toString());
            } 
            else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Debe proporcionar el DNI del titular (dniTitular) o el ID de inscripción (inscripcionId)");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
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
            
            // Validar campos obligatorios del socio
            if (!requestBody.containsKey("nombre") || requestBody.get("nombre") == null || requestBody.get("nombre").toString().trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El nombre es obligatorio");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!requestBody.containsKey("apellidos") || requestBody.get("apellidos") == null || requestBody.get("apellidos").toString().trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Los apellidos son obligatorios");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!requestBody.containsKey("fechaNacimiento") || requestBody.get("fechaNacimiento") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "La fecha de nacimiento es obligatoria (formato: YYYY-MM-DD)");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!requestBody.containsKey("direccion") || requestBody.get("direccion") == null || requestBody.get("direccion").toString().trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "La dirección es obligatoria");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!requestBody.containsKey("tituloPatron") || requestBody.get("tituloPatron") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El campo tituloPatron es obligatorio (true/false)");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Crear el nuevo socio
            Socio nuevoSocio = new Socio();
            nuevoSocio.setDni(dni);
            nuevoSocio.setNombre(requestBody.get("nombre").toString().trim());
            nuevoSocio.setApellidos(requestBody.get("apellidos").toString().trim());
            
            // Procesar fecha de nacimiento
            try {
                nuevoSocio.setFechaNacimiento(LocalDate.parse(requestBody.get("fechaNacimiento").toString()));
            } catch (Exception e) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Formato de fecha de nacimiento inválido. Use formato YYYY-MM-DD");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            nuevoSocio.setDireccion(requestBody.get("direccion").toString().trim());
            nuevoSocio.setFechaAlta(LocalDate.now());
            
            // Procesar título de patrón
            boolean tituloPatron = Boolean.parseBoolean(requestBody.get("tituloPatron").toString());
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
            
            // Actualizar la cuota de la inscripción familiar según los miembros actuales
            actualizarCuotaFamiliar(inscripcionId);
            
            // Obtener la inscripción actualizada para mostrar la nueva cuota
            Inscripcion inscripcionActualizada = inscripcionRepository.findInscripcionById(inscripcionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Socio familiar creado exitosamente");
            response.put("socio", nuevoSocio);
            response.put("cuotaActualizada", inscripcionActualizada.getCuota());
            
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
            // Individual: 300€ fija, Familiar: 300€ base (se actualizará con los miembros)
            float cuota = 300.0f;
            nuevaInscripcion.setCuota(cuota);
            nuevaInscripcion.setFechaCreacion(LocalDate.now());
            
            // Insertar la inscripción
            int filasInscripcion = inscripcionRepository.addInscripcion(nuevaInscripcion);
            if (filasInscripcion == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al crear la inscripción");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            // PASO 2: Validar y rellenar los datos del socio titular
            Map<String, Object> datosSocio;
            
            // Determinar de dónde obtener los datos del socio
            if (requestBody.containsKey("socio") && requestBody.get("socio") instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> temp = (Map<String, Object>) requestBody.get("socio");
                datosSocio = temp;
            } else {
                // Si no hay objeto socio, usar el nivel superior del requestBody
                datosSocio = requestBody;
            }
            
            // Validar campos obligatorios del socio titular
            if (!datosSocio.containsKey("nombre") || datosSocio.get("nombre") == null || datosSocio.get("nombre").toString().trim().isEmpty()) {
                // Eliminar la inscripción creada antes de retornar error
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "El nombre del socio titular es obligatorio");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!datosSocio.containsKey("apellidos") || datosSocio.get("apellidos") == null || datosSocio.get("apellidos").toString().trim().isEmpty()) {
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "Los apellidos del socio titular son obligatorios");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!datosSocio.containsKey("fechaNacimiento") || datosSocio.get("fechaNacimiento") == null) {
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "La fecha de nacimiento del socio titular es obligatoria (formato: YYYY-MM-DD)");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!datosSocio.containsKey("direccion") || datosSocio.get("direccion") == null || datosSocio.get("direccion").toString().trim().isEmpty()) {
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "La dirección del socio titular es obligatoria");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (!datosSocio.containsKey("tituloPatron") || datosSocio.get("tituloPatron") == null) {
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "El campo tituloPatron es obligatorio (true/false)");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Crear el socio titular con todos los datos validados
            Socio nuevoSocio = new Socio();
            nuevoSocio.setDni(dniTitular);
            nuevoSocio.setNombre(datosSocio.get("nombre").toString().trim());
            nuevoSocio.setApellidos(datosSocio.get("apellidos").toString().trim());
            
            // Procesar fecha de nacimiento con manejo de errores
            LocalDate fechaNacimientoTitular;
            try {
                fechaNacimientoTitular = LocalDate.parse(datosSocio.get("fechaNacimiento").toString());
            } catch (Exception e) {
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "Formato de fecha de nacimiento inválido. Use formato YYYY-MM-DD");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Validar que el titular sea mayor de edad
            if (!esMayorDeEdad(fechaNacimientoTitular)) {
                inscripcionRepository.deleteInscripcion(nuevoInscripcionId);
                Map<String, String> error = new HashMap<>();
                error.put("error", "El socio titular debe ser mayor de edad (18 años)");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            nuevoSocio.setFechaNacimiento(fechaNacimientoTitular);
            
            nuevoSocio.setDireccion(datosSocio.get("direccion").toString().trim());
            nuevoSocio.setTituloPatron(Boolean.parseBoolean(datosSocio.get("tituloPatron").toString()));
            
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

    /**
     * Verifica si un socio es mayor de edad (18 años o más).
     * @param fechaNacimiento Fecha de nacimiento del socio
     * @return true si es mayor de edad, false en caso contrario
     */
    private boolean esMayorDeEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return false;
        }
        return LocalDate.now().minusYears(18).isAfter(fechaNacimiento) 
            || LocalDate.now().minusYears(18).isEqual(fechaNacimiento);
    }

    /**
     * Calcula la cuota de una inscripción familiar según sus miembros.
     * - Titular (primer adulto): incluido en precio base
     * - Segundo adulto: +250€
     * - Hijos (menores de edad): +100€ cada uno
     * @param inscripcionId ID de la inscripción
     * @return Cuota calculada
     */
    private float calcularCuotaFamiliar(int inscripcionId) {
        List<Socio> miembros = socioRepository.findSociosByInscripcion(inscripcionId);
        
        int adultos = 0;
        int hijos = 0;
        
        for (Socio socio : miembros) {
            if (esMayorDeEdad(socio.getFechaNacimiento())) {
                adultos++;
            } else {
                hijos++;
            }
        }
        
        // Cuota base: primer adulto 300€
        float cuota = 300.0f;
        
        // Segundo adulto: +250€
        if (adultos >= 2) {
            cuota += 250.0f;
        }
        
        // Hijos: +100€ cada uno
        cuota += (hijos * 100.0f);
        
        return cuota;
    }

    /**
     * Actualiza la cuota de una inscripción familiar según sus miembros actuales.
     * @param inscripcionId ID de la inscripción a actualizar
     */
    private void actualizarCuotaFamiliar(int inscripcionId) {
        Inscripcion inscripcion = inscripcionRepository.findInscripcionById(inscripcionId);
        if (inscripcion != null && "familiar".equals(inscripcion.getTipo())) {
            float nuevaCuota = calcularCuotaFamiliar(inscripcionId);
            inscripcion.setCuota(nuevaCuota);
            inscripcionRepository.updateInscripcion(inscripcion);
        }
    }

    // ========================================================================
    // SEMANA 2: OPERACIONES SOBRE SOCIOS (PATCH, PUT, DELETE)
    // ========================================================================

    /**
     * Endpoint 9 (Semana 2): Actualizar campos de un socio (excepto DNI).
     * PATCH /api/socios/{dni}
     * 
     * @param dni DNI del socio a actualizar
     * @param requestBody Mapa con los campos a actualizar
     * @return Socio actualizado o mensaje de error
     */
    @PatchMapping("/socios/{dni}")
    public ResponseEntity<?> updateSocio(@PathVariable String dni, @RequestBody Map<String, Object> requestBody) {
        try {
            // Buscar el socio existente
            Socio socioExistente = socioRepository.findSocioByDni(dni);
            
            if (socioExistente == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio con DNI: " + dni);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Actualizar solo los campos que vienen en el requestBody
            if (requestBody.containsKey("nombre")) {
                socioExistente.setNombre(requestBody.get("nombre").toString());
            }
            
            if (requestBody.containsKey("apellidos")) {
                socioExistente.setApellidos(requestBody.get("apellidos").toString());
            }
            
            if (requestBody.containsKey("fechaNacimiento")) {
                socioExistente.setFechaNacimiento(LocalDate.parse(requestBody.get("fechaNacimiento").toString()));
            }
            
            if (requestBody.containsKey("direccion")) {
                socioExistente.setDireccion(requestBody.get("direccion").toString());
            }
            
            if (requestBody.containsKey("tituloPatron")) {
                socioExistente.setTituloPatron(Boolean.parseBoolean(requestBody.get("tituloPatron").toString()));
            }
            
            // Actualizar el socio en la base de datos
            int filasActualizadas = socioRepository.updateSocio(socioExistente);
            
            if (filasActualizadas == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al actualizar el socio");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Socio actualizado exitosamente");
            response.put("socio", socioExistente);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al actualizar el socio: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 10 (Semana 2): Eliminar un socio con gestión automática de inscripciones.
     * DELETE /api/socios/{dni}
     * 
     * Comportamiento según el tipo de inscripción:
     * - Inscripción individual: Se elimina el socio y la inscripción
     * - Inscripción familiar (no titular): Se elimina solo el socio
     * - Inscripción familiar (titular):
     *   - Si hay otro miembro mayor de edad: Se elimina el titular y el siguiente mayor de edad pasa a ser titular
     *   - Si NO hay otro mayor de edad: Se eliminan todos los socios y la inscripción
     *   - Si está solo: Se elimina el socio y la inscripción
     * 
     * @param dni DNI del socio a eliminar
     * @return Mensaje de confirmación o error
     */
    @DeleteMapping("/socios/{dni}")
    public ResponseEntity<?> deleteSocio(@PathVariable String dni) {
        try {
            // Buscar el socio
            Socio socio = socioRepository.findSocioByDni(dni);
            
            if (socio == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio con DNI: " + dni);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que el socio tiene inscripción
            if (socio.getInscripcionId() == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El socio no tiene inscripción asociada");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            int inscripcionId = socio.getInscripcionId();
            Inscripcion inscripcion = inscripcionRepository.findInscripcionById(inscripcionId);
            
            if (inscripcion == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró la inscripción del socio");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("dni", dni);
            
            // CASO 1: INSCRIPCIÓN INDIVIDUAL
            if ("individual".equalsIgnoreCase(inscripcion.getTipo())) {
                // Eliminar el socio
                int filasSocio = socioRepository.deleteSocio(dni);
                if (filasSocio == 0) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Error al eliminar el socio");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
                }
                
                // Eliminar la inscripción
                int filasInscripcion = inscripcionRepository.deleteInscripcion(inscripcionId);
                if (filasInscripcion == 0) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Error al eliminar la inscripción");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
                }
                
                response.put("mensaje", "Socio e inscripción individual eliminados exitosamente");
                response.put("inscripcionEliminada", inscripcionId);
                return ResponseEntity.ok(response);
            }
            
            // CASO 2 y 3: INSCRIPCIÓN FAMILIAR
            List<Socio> miembros = socioRepository.findSociosByInscripcion(inscripcionId);
            
            // CASO 2: El socio NO es titular
            if (!socio.isEsTitular()) {
                // Eliminar solo el socio
                int filasSocio = socioRepository.deleteSocio(dni);
                if (filasSocio == 0) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Error al eliminar el socio");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
                }
                
                // Actualizar la cuota de la inscripción familiar
                actualizarCuotaFamiliar(inscripcionId);
                
                response.put("mensaje", "Socio eliminado exitosamente de la inscripción familiar");
                response.put("inscripcionId", inscripcionId);
                response.put("cuotaActualizada", inscripcionRepository.findInscripcionById(inscripcionId).getCuota());
                return ResponseEntity.ok(response);
            }
            
            // CASO 3: El socio ES TITULAR de inscripción familiar
            // Si está solo en la inscripción
            if (miembros.size() == 1) {
                // Eliminar el socio
                int filasSocio = socioRepository.deleteSocio(dni);
                if (filasSocio == 0) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Error al eliminar el socio");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
                }
                
                // Eliminar la inscripción
                int filasInscripcion = inscripcionRepository.deleteInscripcion(inscripcionId);
                if (filasInscripcion == 0) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Error al eliminar la inscripción");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
                }
                
                response.put("mensaje", "Titular e inscripción familiar eliminados (estaba solo)");
                response.put("inscripcionEliminada", inscripcionId);
                return ResponseEntity.ok(response);
            }
            
            // Buscar otro miembro mayor de edad para convertirlo en titular
            Socio nuevoTitular = null;
            for (Socio miembro : miembros) {
                if (!miembro.getDni().equals(dni) && esMayorDeEdad(miembro.getFechaNacimiento())) {
                    nuevoTitular = miembro;
                    break;
                }
            }
            
            // Si hay otro mayor de edad: transferir titularidad
            if (nuevoTitular != null) {
                // Eliminar el titular actual
                int filasSocio = socioRepository.deleteSocio(dni);
                if (filasSocio == 0) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Error al eliminar el socio titular");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
                }
                
                // Convertir al nuevo socio en titular
                nuevoTitular.setEsTitular(true);
                int filasActualizadas = socioRepository.updateSocio(nuevoTitular);
                if (filasActualizadas == 0) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Error al asignar nuevo titular");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
                }
                
                // Actualizar la cuota
                actualizarCuotaFamiliar(inscripcionId);
                
                response.put("mensaje", "Titular eliminado y titularidad transferida exitosamente");
                response.put("nuevoTitular", nuevoTitular.getDni());
                response.put("inscripcionId", inscripcionId);
                response.put("cuotaActualizada", inscripcionRepository.findInscripcionById(inscripcionId).getCuota());
                return ResponseEntity.ok(response);
            }
            
            // No hay otro mayor de edad: eliminar todos los socios y la inscripción
            for (Socio miembro : miembros) {
                socioRepository.deleteSocio(miembro.getDni());
            }
            
            int filasInscripcion = inscripcionRepository.deleteInscripcion(inscripcionId);
            if (filasInscripcion == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al eliminar la inscripción");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            response.put("mensaje", "Titular eliminado. No había otro mayor de edad: todos los socios e inscripción eliminados");
            response.put("sociosEliminados", miembros.size());
            response.put("inscripcionEliminada", inscripcionId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al eliminar el socio: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // ========================================================================
    // SEMANA 2: OPERACIONES SOBRE INSCRIPCIONES (PUT, PATCH, DELETE)
    // ========================================================================

    /**
     * Endpoint 11 (Semana 2): Convertir inscripción individual a familiar.
     * PUT /api/inscripciones/{dniTitular}/convertir-familiar
     * 
     * @param dniTitular DNI del socio titular de la inscripción
     * @return Inscripción actualizada o mensaje de error
     */
    @PutMapping("/inscripciones/{dniTitular}/convertir-familiar")
    public ResponseEntity<?> convertirInscripcionAFamiliar(@PathVariable String dniTitular) {
        try {
            // Buscar el socio titular
            Socio titular = socioRepository.findSocioByDni(dniTitular);
            
            if (titular == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio con DNI: " + dniTitular);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que es titular
            if (!titular.isEsTitular()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El socio con DNI " + dniTitular + " no es titular de ninguna inscripción");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Buscar la inscripción
            Inscripcion inscripcion = inscripcionRepository.findInscripcionById(titular.getInscripcionId());
            
            if (inscripcion == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró la inscripción del titular");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que la inscripción es individual
            if ("familiar".equals(inscripcion.getTipo())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "La inscripción ya es de tipo familiar");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
            }
            
            // Convertir a familiar
            inscripcion.setTipo("familiar");
            
            // Calcular la cuota según los miembros actuales (mínimo 300€ para el titular)
            actualizarCuotaFamiliar(inscripcion.getInscripcionId());
            
            // Actualizar en la base de datos
            int filasActualizadas = inscripcionRepository.updateInscripcion(inscripcion);
            
            if (filasActualizadas == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al actualizar la inscripción");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            // Obtener la inscripción actualizada
            Inscripcion inscripcionActualizada = inscripcionRepository.findInscripcionById(inscripcion.getInscripcionId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Inscripción convertida a familiar exitosamente");
            response.put("inscripcion", inscripcionActualizada);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al convertir la inscripción: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 12 (Semana 2): Vincular un miembro a una inscripción familiar.
     * PATCH /api/inscripciones/{dniTitular}/vincular-miembro
     * 
     * Se asume que el nuevo miembro ya está registrado como socio previamente.
     * 
     * @param dniTitular DNI del socio titular de la inscripción familiar
     * @param requestBody Mapa con el DNI del miembro a vincular
     * @return Mensaje de confirmación o error
     */
    @PatchMapping("/inscripciones/{dniTitular}/vincular-miembro")
    public ResponseEntity<?> vincularMiembroAFamiliar(@PathVariable String dniTitular, 
                                                       @RequestBody Map<String, Object> requestBody) {
        try {
            // Validar que el DNI del miembro esté presente
            if (!requestBody.containsKey("dniMiembro") || requestBody.get("dniMiembro") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El DNI del miembro es obligatorio");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            String dniMiembro = requestBody.get("dniMiembro").toString();
            
            // Buscar el socio titular
            Socio titular = socioRepository.findSocioByDni(dniTitular);
            
            if (titular == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio titular con DNI: " + dniTitular);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que es titular
            if (!titular.isEsTitular()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El socio con DNI " + dniTitular + " no es titular de ninguna inscripción");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Buscar la inscripción
            Inscripcion inscripcion = inscripcionRepository.findInscripcionById(titular.getInscripcionId());
            
            if (inscripcion == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró la inscripción del titular");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que la inscripción es familiar
            if (!"familiar".equals(inscripcion.getTipo())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "La inscripción debe ser de tipo familiar para vincular miembros");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Buscar el socio miembro
            Socio miembro = socioRepository.findSocioByDni(dniMiembro);
            
            if (miembro == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio con DNI: " + dniMiembro + ". El miembro debe estar registrado previamente.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Si el miembro ya está vinculado a una inscripción, desvincularlo
            int inscripcionAnteriorId = 0;
            boolean eraTitular = false;
            
            if (miembro.getInscripcionId() != 0) {
                inscripcionAnteriorId = miembro.getInscripcionId();
                eraTitular = miembro.isEsTitular();
                
                // Si era titular de su inscripción anterior, eliminar esa inscripción
                if (eraTitular) {
                    Inscripcion inscripcionAnterior = inscripcionRepository.findInscripcionById(inscripcionAnteriorId);
                    
                    if (inscripcionAnterior != null) {
                        // Obtener todos los miembros de la inscripción anterior
                        List<Socio> miembrosAnteriores = socioRepository.findSociosByInscripcion(inscripcionAnteriorId);
                        
                        // Desvincular a todos los miembros de la inscripción anterior
                        for (Socio socioAnterior : miembrosAnteriores) {
                            if (!socioAnterior.getDni().equals(dniMiembro)) {
                                socioAnterior.setInscripcionId(0);
                                socioAnterior.setEsTitular(false);
                                socioRepository.updateSocio(socioAnterior);
                            }
                        }
                        
                        // Eliminar la inscripción anterior
                        inscripcionRepository.deleteInscripcion(inscripcionAnteriorId);
                    }
                } else {
                    // Si no era titular, solo actualizar la cuota de la inscripción anterior después
                    // (se hará al final si la inscripción aún existe)
                }
            }
            
            // Vincular el miembro a la nueva inscripción familiar
            miembro.setInscripcionId(inscripcion.getInscripcionId());
            miembro.setEsTitular(false); // No es titular en la nueva inscripción
            
            // Actualizar en la base de datos
            int filasActualizadas = socioRepository.updateSocio(miembro);
            
            if (filasActualizadas == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al vincular el miembro a la inscripción");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            // Si había una inscripción anterior y no era titular, actualizar su cuota
            if (inscripcionAnteriorId != 0 && !eraTitular) {
                Inscripcion inscripcionAnterior = inscripcionRepository.findInscripcionById(inscripcionAnteriorId);
                if (inscripcionAnterior != null && "familiar".equals(inscripcionAnterior.getTipo())) {
                    actualizarCuotaFamiliar(inscripcionAnteriorId);
                }
            }
            
            // Actualizar la cuota de la nueva inscripción familiar según los miembros actuales
            actualizarCuotaFamiliar(inscripcion.getInscripcionId());
            
            // Obtener la inscripción actualizada para mostrar la nueva cuota
            Inscripcion inscripcionActualizada = inscripcionRepository.findInscripcionById(inscripcion.getInscripcionId());
            
            Map<String, Object> response = new HashMap<>();
            String mensaje = "Miembro vinculado exitosamente a la inscripción familiar";
            if (inscripcionAnteriorId != 0) {
                if (eraTitular) {
                    mensaje += ". Se eliminó su inscripción anterior (ID: " + inscripcionAnteriorId + ") donde era titular";
                } else {
                    mensaje += ". Se desvinculó de su inscripción anterior (ID: " + inscripcionAnteriorId + ")";
                }
            }
            response.put("mensaje", mensaje);
            response.put("inscripcionId", inscripcion.getInscripcionId());
            response.put("miembro", miembro);
            response.put("cuotaActualizada", inscripcionActualizada.getCuota());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al vincular el miembro: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 13 (Semana 2): Desvincular un miembro de una inscripción familiar.
     * PATCH /api/inscripciones/{dniTitular}/desvincular-miembro
     * 
     * El socio se desvincula pero NO se elimina de la base de datos.
     * 
     * @param dniTitular DNI del socio titular de la inscripción familiar
     * @param requestBody Mapa con el DNI del miembro a desvincular
     * @return Mensaje de confirmación o error
     */
    @PatchMapping("/inscripciones/{dniTitular}/desvincular-miembro")
    public ResponseEntity<?> desvincularMiembroDeFamiliar(@PathVariable String dniTitular, 
                                                            @RequestBody Map<String, Object> requestBody) {
        try {
            // Validar que el DNI del miembro esté presente
            if (!requestBody.containsKey("dniMiembro") || requestBody.get("dniMiembro") == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El DNI del miembro es obligatorio");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            String dniMiembro = requestBody.get("dniMiembro").toString();
            
            // Buscar el socio titular
            Socio titular = socioRepository.findSocioByDni(dniTitular);
            
            if (titular == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio titular con DNI: " + dniTitular);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que es titular
            if (!titular.isEsTitular()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El socio con DNI " + dniTitular + " no es titular de ninguna inscripción");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Buscar el socio miembro
            Socio miembro = socioRepository.findSocioByDni(dniMiembro);
            
            if (miembro == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio con DNI: " + dniMiembro);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que el miembro está vinculado a la inscripción del titular
            if (miembro.getInscripcionId() != titular.getInscripcionId()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El socio con DNI " + dniMiembro + " no pertenece a la inscripción del titular");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Verificar que el miembro no es el titular
            if (miembro.isEsTitular()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se puede desvincular al titular de su propia inscripción");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // Desvincular el miembro y crear una nueva inscripción individual
            int inscripcionIdAnterior = miembro.getInscripcionId();
            
            // Crear una nueva inscripción individual para el socio desvinculado
            Inscripcion nuevaInscripcion = new Inscripcion();
            int nuevaInscripcionId = generarNuevoInscripcionId();
            nuevaInscripcion.setInscripcionId(nuevaInscripcionId);
            nuevaInscripcion.setTipo("Individual");
            nuevaInscripcion.setCuota(300.0f);
            nuevaInscripcion.setFechaCreacion(LocalDate.now());
            
            int filasInscripcion = inscripcionRepository.addInscripcion(nuevaInscripcion);
            
            if (filasInscripcion == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al crear la nueva inscripción individual para el miembro");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            // Actualizar el socio con la nueva inscripción individual
            miembro.setInscripcionId(nuevaInscripcionId);
            miembro.setEsTitular(true); // Ahora es titular de su propia inscripción individual
            
            // Actualizar en la base de datos
            int filasActualizadas = socioRepository.updateSocio(miembro);
            
            if (filasActualizadas == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al desvincular el miembro de la inscripción");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            // Actualizar la cuota de la inscripción familiar según los miembros actuales
            actualizarCuotaFamiliar(inscripcionIdAnterior);
            
            // Obtener la inscripción familiar actualizada
            Inscripcion inscripcionFamiliarActualizada = inscripcionRepository.findInscripcionById(inscripcionIdAnterior);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Miembro desvinculado exitosamente de la inscripción familiar y creada una nueva inscripción individual");
            response.put("socio", miembro);
            response.put("nuevaInscripcionId", nuevaInscripcionId);
            response.put("cuotaIndividual", 300.0f);
            response.put("cuotaFamiliarActualizada", inscripcionFamiliarActualizada.getCuota());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al desvincular el miembro: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Endpoint 14 (Semana 2): Cancelar una inscripción (individual o familiar).
     * DELETE /api/inscripciones/titular/{dniTitular}
     * 
     * Comportamiento:
     * - Inscripción individual: Se elimina la inscripción y el socio titular
     * - Inscripción familiar: Se elimina la inscripción, se elimina el titular,
     *   y cada miembro recibe automáticamente una nueva inscripción individual (300€)
     * 
     * @param dniTitular DNI del socio titular de la inscripción
     * @return Mensaje de confirmación o error
     */
    @DeleteMapping("/inscripciones/titular/{dniTitular}")
    public ResponseEntity<?> cancelarInscripcion(@PathVariable String dniTitular) {
        try {
            // Buscar el socio titular
            Socio titular = socioRepository.findSocioByDni(dniTitular);
            
            if (titular == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró ningún socio con DNI: " + dniTitular);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Verificar que es titular
            if (!titular.isEsTitular()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El socio con DNI " + dniTitular + " no es titular de ninguna inscripción");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            int inscripcionId = titular.getInscripcionId();
            
            // Buscar la inscripción
            Inscripcion inscripcion = inscripcionRepository.findInscripcionById(inscripcionId);
            
            if (inscripcion == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se encontró la inscripción del titular");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            // Obtener todos los socios de la inscripción
            List<Socio> miembros = socioRepository.findSociosByInscripcion(inscripcionId);
            
            String tipoInscripcion = inscripcion.getTipo();
            int sociosConInscripcionNueva = 0;
            
            if ("familiar".equalsIgnoreCase(tipoInscripcion)) {
                // Para inscripción familiar: crear inscripciones individuales para los miembros no titulares
                for (Socio socio : miembros) {
                    if (!socio.getDni().equals(dniTitular)) {
                        // Crear una nueva inscripción individual para este miembro
                        Inscripcion nuevaInscripcion = new Inscripcion();
                        int nuevaInscripcionId = generarNuevoInscripcionId();
                        nuevaInscripcion.setInscripcionId(nuevaInscripcionId);
                        nuevaInscripcion.setTipo("Individual");
                        nuevaInscripcion.setCuota(300.0f);
                        nuevaInscripcion.setFechaCreacion(LocalDate.now());
                        
                        int filasInscripcion = inscripcionRepository.addInscripcion(nuevaInscripcion);
                        
                        if (filasInscripcion > 0) {
                            // Actualizar el socio con la nueva inscripción individual
                            socio.setInscripcionId(nuevaInscripcionId);
                            socio.setEsTitular(true); // Ahora es titular de su propia inscripción
                            socioRepository.updateSocio(socio);
                            sociosConInscripcionNueva++;
                        }
                    }
                }
            }
            
            // Eliminar el socio titular
            int filasSocioEliminado = socioRepository.deleteSocio(dniTitular);
            
            if (filasSocioEliminado == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al eliminar el socio titular");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            // Eliminar la inscripción
            int filasEliminadas = inscripcionRepository.deleteInscripcion(inscripcionId);
            
            if (filasEliminadas == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Error al cancelar la inscripción");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Inscripción cancelada exitosamente");
            response.put("inscripcionId", inscripcionId);
            response.put("tipoInscripcion", tipoInscripcion);
            response.put("titularEliminado", dniTitular);
            
            if ("familiar".equalsIgnoreCase(tipoInscripcion)) {
                response.put("miembrosConInscripcionIndividual", sociosConInscripcionNueva);
                response.put("detalle", "Se crearon inscripciones individuales (300€) para los " + sociosConInscripcionNueva + " miembros restantes");
            } else {
                response.put("detalle", "Inscripción individual eliminada junto con el socio titular");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al cancelar la inscripción: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
