package gm1_3.es.uco.pw.practica1.controller;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import gm1_3.es.uco.pw.practica1.model.domain.Inscripcion;
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;

/**
 * Controlador para la gestión de socios e inscripciones del club náutico.
 * Maneja vistas HTML y endpoints API para operaciones CRUD de socios.
 */
@Controller
public class SociosController {

    private final SocioInscripcionRepository repo;
    private final PatronRepository patronRepo;

    public SociosController(SocioInscripcionRepository repo, PatronRepository patronRepo) {
        this.repo = repo;
        this.patronRepo = patronRepo;
    }

    // -----------------------
    // VISTAS HTML (Thymeleaf)
    // -----------------------

    /**
     * Listar todos los socios del club.
     * @param model Modelo para pasar datos a la vista
     * @return Vista con listado de socios
     */
    @GetMapping("/socios")
    public String listarSocios(Model model) {
        List<Socio> socios = repo.findAllSocios();
        model.addAttribute("socios", socios);
        return "socios/list";
    }

    /**
     * Paso 0: Mostrar opciones para seleccionar tipo de inscripción (nueva o existente)
     */
    @GetMapping("/socios/inscribir")
    public String mostrarSeleccionTipoInscripcion() {
        return "socios/seleccionar-tipo-inscripcion";
    }

    /**
     * Paso 1a: Mostrar formulario para crear nueva inscripción
     */
    @GetMapping("/socios/inscribir/nueva-inscripcion")
    public String mostrarFormularioNuevaInscripcion() {
        return "socios/nueva-inscripcion-form";
    }

    /**
     * Paso 1a: Procesar creación de nueva inscripción y redirigir a formulario de socio
     */
    @PostMapping("/socios/inscribir/nueva-inscripcion")
    public String crearInscripcionYMostrarFormularioSocio(
            @RequestParam String tipo,
            @RequestParam Float cuota,
            Model model
    ) {
        try {
            // Validar tipo de inscripción
            if (!tipo.equals("individual") && !tipo.equals("familiar")) {
                model.addAttribute("error", "Tipo de inscripción inválido.");
                return "error";
            }

            // Generar ID automático
            List<Inscripcion> inscripciones = repo.findAllInscripciones();
            int nuevoId = 1;
            if (!inscripciones.isEmpty()) {
                nuevoId = inscripciones.stream()
                    .mapToInt(Inscripcion::getInscripcionId)
                    .max()
                    .orElse(0) + 1;
            }

            LocalDate fechaCreacion = LocalDate.now();
            Inscripcion nuevaInscripcion = new Inscripcion(nuevoId, tipo, cuota, fechaCreacion);
            
            int rows = repo.addInscripcion(nuevaInscripcion);
            if (rows > 0) {
                // Redirigir al formulario de datos del socio con el ID de la inscripción creada
                return "redirect:/socios/inscribir/con-inscripcion?inscripcionId=" + nuevoId;
            } else {
                model.addAttribute("error", "No se pudo crear la inscripción.");
                return "error";
            }
        } catch (Exception ex) {
            model.addAttribute("error", "Error al crear inscripción: " + ex.getMessage());
            return "error";
        }
    }

    /**
     * Paso 1b: Mostrar lista de inscripciones existentes para seleccionar
     */
    @GetMapping("/socios/inscribir/seleccionar-inscripcion")
    public String mostrarSeleccionInscripcionExistente(Model model) {
        List<Inscripcion> inscripciones = repo.findAllInscripciones();
        model.addAttribute("inscripciones", inscripciones);
        model.addAttribute("repo", repo);
        return "socios/seleccionar-inscripcion-existente";
    }

    /**
     * Paso 2: Mostrar formulario de datos del socio (después de seleccionar/crear inscripción)
     */
    @GetMapping("/socios/inscribir/con-inscripcion")
    public String mostrarFormularioDatosSocio(
            @RequestParam Integer inscripcionId,
            Model model
    ) {
        // Validar que la inscripción existe
        Inscripcion inscripcion = repo.findInscripcionById(inscripcionId);
        if (inscripcion == null) {
            model.addAttribute("error", "Inscripción no encontrada: " + inscripcionId);
            return "error";
        }
        
        if ("individual".equals(inscripcion.getTipo())) {
            int numSocios = repo.countSociosByInscripcion(inscripcionId);
            if (numSocios >= 1) {
                model.addAttribute("error", "Las inscripciones individuales no pueden tener más de 1 socio. Por favor, convierta la inscripción a familiar primero.");
                return "error";
            }
        }
        
        List<Socio> sociosExistentes = repo.findSociosByInscripcion(inscripcionId);
        boolean tieneTitular = sociosExistentes.stream().anyMatch(Socio::isEsTitular);
        
        model.addAttribute("inscripcionId", inscripcionId);
        model.addAttribute("tieneTitular", tieneTitular);
        model.addAttribute("numSociosExistentes", sociosExistentes.size());
        
        return "socios/datos-socio-form";
    }

    /**
     * Paso 3: Guardar el socio con la inscripción asociada
     */
    @PostMapping("/socios/inscribir/guardar")
    public String guardarSocio(
            @RequestParam String dni,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String fechaNacimiento,
            @RequestParam String direccion,
            @RequestParam(defaultValue = "false") boolean tituloPatron,
            @RequestParam(defaultValue = "true") boolean esTitular,
            @RequestParam Integer inscripcionId,
            Model model
    ) {
        try {
            // Validar que el socio no exista ya
            Socio existente = repo.findSocioByDni(dni);
            if (existente != null) {
                model.addAttribute("error", "Ya existe un socio registrado con el DNI: " + dni);
                return "error";
            }

            // Validar que la inscripción existe
            Inscripcion inscripcion = repo.findInscripcionById(inscripcionId);
            if (inscripcion == null) {
                model.addAttribute("error", "Inscripción no encontrada: " + inscripcionId);
                return "error";
            }

            LocalDate fn = LocalDate.parse(fechaNacimiento);
            LocalDate fechaAlta = LocalDate.now();

            // Validar mayoría de edad (18 años)
            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            if (fn.isAfter(hace18Anos)) {
                model.addAttribute("error", "El socio debe ser mayor de 18 años.");
                return "error";
            }

            Socio socio = new Socio(dni, nombre, apellidos, fn, direccion, fechaAlta, tituloPatron, esTitular, inscripcionId);
            int rows = repo.addSocio(socio);
            if (rows > 0) {
                if (tituloPatron) {
                    Patron patron = new Patron(dni, nombre, apellidos, fn, LocalDate.now());
                    patronRepo.addPatron(patron);
                }
                return "redirect:/socios";
            } else {
                model.addAttribute("error", "No se pudo insertar el socio en la base de datos.");
                return "error";
            }
        } catch (DateTimeException dte) {
            model.addAttribute("error", "Formato de fecha inválido. Use yyyy-MM-dd.");
            return "error";
        } catch (Exception ex) {
            model.addAttribute("error", "Error al insertar socio: " + ex.getMessage());
            return "error";
        }
    }

    /**
     * Mostrar vista de ampliación de inscripción.
     */
    @GetMapping("/inscripciones/{id}/ampliar")
    public String mostrarAmpliarInscripcion(@PathVariable int id, Model model) {
        model.addAttribute("inscripcionId", id);
        return "inscripciones/ampliar";
    }

    /**
     * Ampliar inscripción individual a familiar.
     * Agregado para incluir nuevo miembro a inscripción
     */
    @PostMapping("/inscripciones/{id}/ampliar")
    public String ampliarInscripcion(
            @PathVariable("id") int inscripcionId,
            @RequestParam String dni,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String fechaNacimiento,
            @RequestParam String direccion,
            @RequestParam(defaultValue = "false") boolean esTitular,
            @RequestParam(defaultValue = "false") boolean tituloPatron,
            Model model
    ) {
        try {
            // Validar que el socio no exista ya
            Socio existente = repo.findSocioByDni(dni);
            if (existente != null) {
                model.addAttribute("error", "Ya existe un socio registrado con el DNI: " + dni);
                return "error";
            }

            Inscripcion ins = repo.findInscripcionById(inscripcionId);
            if (ins == null) {
                model.addAttribute("error", "Inscripción no encontrada: " + inscripcionId);
                return "error";
            }
            LocalDate fn = LocalDate.parse(fechaNacimiento);
            Socio nuevo = new Socio(dni, nombre, apellidos, fn, direccion, LocalDate.now(), tituloPatron, esTitular, inscripcionId);
            int rows = repo.addSocio(nuevo);
            if (rows > 0) {
                if (tituloPatron) {
                    Patron patron = new Patron(dni, nombre, apellidos, fn, LocalDate.now());
                    patronRepo.addPatron(patron);
                }
                return "redirect:/inscripciones";
            } else {
                model.addAttribute("error", "No se pudo añadir el nuevo miembro a la inscripción.");
                return "error";
            }
        } catch (DateTimeException dte) {
            model.addAttribute("error", "Formato de fecha inválido. Use yyyy-MM-dd.");
            return "error";
        } catch (Exception ex) {
            model.addAttribute("error", "Error al ampliar inscripción: " + ex.getMessage());
            return "error";
        }
    }

    /**
     * Mostrar vista para actualizar título de patrón.
     */
    @GetMapping("/socios/{dni}/titulo")
    public String mostrarTituloPatron(@PathVariable String dni, Model model) {
        Socio s = repo.findSocioByDni(dni);
        if (s == null) {
            model.addAttribute("error", "Socio no encontrado: " + dni);
            return "error";
        }
        model.addAttribute("socio", s);
        return "socios/titulo-patron";
    }

    /**
     * Incorporar o actualizar título de patrón de embarcación.
     * Actualiza el campo tituloPatron del socio
     */
    @PostMapping("/socios/{dni}/titulo")
    public String incorporarTituloPatron(
            @PathVariable String dni,
            @RequestParam(defaultValue = "false") boolean tieneTitulo,
            Model model
    ) {
        try {
            Socio s = repo.findSocioByDni(dni);
            if (s == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }
            
            if (tieneTitulo && !s.isTituloPatron()) {
                // Verificar si ya existe en la tabla PATRON
                Patron patronExistente = patronRepo.findByDni(dni);
                if (patronExistente == null) {
                    Patron patron = new Patron(
                        s.getDni(), 
                        s.getNombre(), 
                        s.getApellidos(), 
                        s.getFechaNacimiento(), 
                        LocalDate.now()
                    );
                    patronRepo.addPatron(patron);
                }
            }
            else if (!tieneTitulo && s.isTituloPatron()) {
                patronRepo.deletePatron(dni);
            }
            
            s.setTituloPatron(tieneTitulo);
            int rows = repo.updateSocio(s);
            if (rows > 0) {
                return "redirect:/socios";
            } else {
                model.addAttribute("error", "No se pudo actualizar el socio.");
                return "error";
            }
        } catch (Exception ex) {
            model.addAttribute("error", "Error al actualizar socio: " + ex.getMessage());
            return "error";
        }
    }

    /**
     * Buscar socio por DNI y mostrar sus datos.
     * @param dni DNI del socio a buscar
     * @param model Modelo para pasar datos a la vista
     * @return Vista con información del socio
     */
    @GetMapping("/socios/buscar")
    public String buscarSocio(@RequestParam(required = false) String dni, Model model) {
        if (dni != null && !dni.isBlank()) {
            dni = dni.trim();
            try {
                Socio s = repo.findSocioByDni(dni);
                if (s != null) {
                    model.addAttribute("socio", s);
                } else {
                    model.addAttribute("error", "No se encontró ningún socio con DNI: " + dni);
                }
            } catch (Exception e) {
                model.addAttribute("error", "Error al buscar el socio: " + e.getMessage());
            }
        }
        return "socios/findSocioByDni";
    }

    /**
     * Mostrar formulario para editar un socio
     */
    @GetMapping("/socios/{dni}/editar")
    public String mostrarFormularioEditar(@PathVariable String dni, Model model) {
        Socio socio = repo.findSocioByDni(dni);
        if (socio == null) {
            model.addAttribute("error", "Socio no encontrado: " + dni);
            return "error";
        }
        model.addAttribute("socio", socio);
        return "socios/editar";
    }

    /**
     * Guardar cambios de un socio
     * No permite cambiar DNI ni cambiar el estado de titular
     */
    @PostMapping("/socios/{dni}/editar")
    public String guardarEdicionSocio(
            @PathVariable String dni,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String direccion,
            @RequestParam(defaultValue = "false") boolean tituloPatron,
            Model model
    ) {
        try {
            Socio socio = repo.findSocioByDni(dni);
            if (socio == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }

            if (tituloPatron && !socio.isTituloPatron()) {
                // Se está activando el título de patrón
                Patron patronExistente = patronRepo.findByDni(dni);
                if (patronExistente == null) {
                    Patron patron = new Patron(
                        socio.getDni(), 
                        nombre, 
                        apellidos, 
                        socio.getFechaNacimiento(), 
                        LocalDate.now()
                    );
                    patronRepo.addPatron(patron);
                } else {
                    // Actualizar datos del patrón existente
                    patronExistente.setNombre(nombre);
                    patronExistente.setApellidos(apellidos);
                    patronRepo.updatePatron(patronExistente);
                }
            } else if (!tituloPatron && socio.isTituloPatron()) {
                // Se está desactivando el título de patrón
                patronRepo.deletePatron(dni);
            } else if (tituloPatron && socio.isTituloPatron()) {
                // Ya era patrón y sigue siéndolo, actualizar datos en tabla PATRON
                Patron patronExistente = patronRepo.findByDni(dni);
                if (patronExistente != null) {
                    patronExistente.setNombre(nombre);
                    patronExistente.setApellidos(apellidos);
                    patronRepo.updatePatron(patronExistente);
                }
            }

            socio.setNombre(nombre);
            socio.setApellidos(apellidos);
            socio.setDireccion(direccion);
            socio.setTituloPatron(tituloPatron);
            // DNI y esTitular NO se modifican

            int rows = repo.updateSocio(socio);
            if (rows > 0) {
                return "redirect:/socios";
            } else {
                model.addAttribute("error", "No se pudo actualizar el socio.");
                return "error";
            }
        } catch (Exception ex) {
            model.addAttribute("error", "Error al editar socio: " + ex.getMessage());
            return "error";
        }
    }

    /**
     * Mostrar página de confirmación para borrar un socio
     */
    @GetMapping("/socios/{dni}/borrar")
    public String mostrarConfirmacionBorrado(@PathVariable String dni, Model model) {
        Socio socio = repo.findSocioByDni(dni);
        if (socio == null) {
            model.addAttribute("error", "Socio no encontrado: " + dni);
            return "error";
        }
        
        Inscripcion inscripcion = repo.findInscripcionById(socio.getInscripcionId());
        model.addAttribute("socio", socio);
        model.addAttribute("inscripcion", inscripcion);
        
        // Si es inscripción familiar y el socio es titular, cargar otros socios para seleccionar nuevo titular
        if (inscripcion != null && "familiar".equals(inscripcion.getTipo()) && socio.isEsTitular()) {
            List<Socio> otrosSocios = repo.findSociosByInscripcion(socio.getInscripcionId())
                .stream()
                .filter(s -> !s.getDni().equals(dni)) // Excluir al socio que se va a borrar
                .toList();
            model.addAttribute("otrosSocios", otrosSocios);
        }
        
        return "socios/confirmar-borrado";
    }

    /**
     * Borrar un socio (después de confirmación)
     */
    @PostMapping("/socios/{dni}/borrar")
    public String borrarSocio(
            @PathVariable String dni,
            @RequestParam(required = false) String nuevoTitularDni,
            Model model
    ) {
        try {
            Socio socio = repo.findSocioByDni(dni);
            if (socio == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }

            Inscripcion inscripcion = repo.findInscripcionById(socio.getInscripcionId());
            
            // Caso 1: Inscripción INDIVIDUAL - borrar directamente
            if (inscripcion == null || "individual".equals(inscripcion.getTipo())) {
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                int rows = repo.deleteSocio(dni);
                if (rows > 0) {
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            // Caso 2: Inscripción FAMILIAR
            if ("familiar".equals(inscripcion.getTipo())) {
                // Si el socio a borrar es titular
                if (socio.isEsTitular()) {
                    // Validar que se proporcionó un nuevo titular
                    if (nuevoTitularDni == null || nuevoTitularDni.isBlank()) {
                        model.addAttribute("error", "Para inscripciones familiares, debe seleccionar un nuevo titular.");
                        model.addAttribute("socio", socio);
                        model.addAttribute("inscripcion", inscripcion);
                        List<Socio> otrosSocios = repo.findSociosByInscripcion(socio.getInscripcionId())
                            .stream()
                            .filter(s -> !s.getDni().equals(dni))
                            .toList();
                        model.addAttribute("otrosSocios", otrosSocios);
                        return "socios/confirmar-borrado";
                    }
                    
                    // Validar que el nuevo titular existe y es mayor de edad
                    Socio nuevoTitular = repo.findSocioByDni(nuevoTitularDni);
                    if (nuevoTitular == null) {
                        model.addAttribute("error", "El nuevo titular seleccionado no existe.");
                        return "error";
                    }
                    
                    // Validar mayoría de edad
                    LocalDate hace18Anos = LocalDate.now().minusYears(18);
                    if (nuevoTitular.getFechaNacimiento().isAfter(hace18Anos)) {
                        model.addAttribute("error", "El nuevo titular debe ser mayor de 18 años.");
                        model.addAttribute("socio", socio);
                        model.addAttribute("inscripcion", inscripcion);
                        List<Socio> otrosSocios = repo.findSociosByInscripcion(socio.getInscripcionId())
                            .stream()
                            .filter(s -> !s.getDni().equals(dni))
                            .toList();
                        model.addAttribute("otrosSocios", otrosSocios);
                        return "socios/confirmar-borrado";
                    }
                    
                    // Asignar nuevo titular
                    nuevoTitular.setEsTitular(true);
                    repo.updateSocio(nuevoTitular);
                }
                
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                
                // Finalmente, borrar al socio
                int rows = repo.deleteSocio(dni);
                if (rows > 0) {
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            return "redirect:/socios";
        } catch (Exception ex) {
            model.addAttribute("error", "Error al borrar socio: " + ex.getMessage());
            return "error";
        }
    }

    // -----------------------
    // ENDPOINTS JSON (API REST)
    // -----------------------

    @GetMapping(value = "/api/socios", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Socio> apiListarSocios() {
        return repo.findAllSocios();
    }

    @GetMapping(value = "/api/inscripciones", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Inscripcion> apiListarInscripciones() {
        return repo.findAllInscripciones();
    }

    @GetMapping(value = "/api/socios/{dni}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> apiGetSocio(@PathVariable String dni) {
        Socio s = repo.findSocioByDni(dni);
        if (s == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(s);
    }

    /**
     * Convertir inscripción individual a familiar
     */
    @PostMapping("/inscripciones/{id}/convertir-familiar")
    public String convertirAFamiliar(@PathVariable int id, Model model) {
        try {
            Inscripcion inscripcion = repo.findInscripcionById(id);
            if (inscripcion == null) {
                model.addAttribute("error", "Inscripción no encontrada: " + id);
                return "error";
            }
            
            if (!"individual".equals(inscripcion.getTipo())) {
                model.addAttribute("error", "La inscripción ya es de tipo familiar.");
                return "error";
            }
            
            // Cambiar tipo a familiar
            inscripcion.setTipo("familiar");
            int rows = repo.updateInscripcion(inscripcion);
            
            if (rows > 0) {
                return "redirect:/socios/inscribir/seleccionar-inscripcion";
            } else {
                model.addAttribute("error", "No se pudo actualizar la inscripción.");
                return "error";
            }
        } catch (Exception ex) {
            model.addAttribute("error", "Error al convertir inscripción: " + ex.getMessage());
            return "error";
        }
    }
}
