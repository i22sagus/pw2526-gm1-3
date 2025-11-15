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

            List<Inscripcion> inscripciones = repo.findAllInscripciones();
            int nuevoId = 1;
            
            if (!inscripciones.isEmpty()) {
                // Obtener todos los IDs existentes y ordenarlos
                java.util.Set<Integer> idsExistentes = inscripciones.stream()
                    .map(Inscripcion::getInscripcionId)
                    .collect(java.util.stream.Collectors.toCollection(java.util.TreeSet::new));
                
                // Buscar el primer hueco disponible en la secuencia
                for (int i = 1; i <= idsExistentes.size() + 1; i++) {
                    if (!idsExistentes.contains(i)) {
                        nuevoId = i;
                        break;
                    }
                }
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
            if (!validarFormatoDNI(dni)) {
                model.addAttribute("error", "DNI inválido. El formato debe ser 8 dígitos numéricos seguidos de una letra mayúscula (Ej: 12345678A)");
                model.addAttribute("inscripcionId", inscripcionId);
                return "error";
            }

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
            
            LocalDate hoy = LocalDate.now();
            if (fn.isAfter(hoy)) {
                model.addAttribute("error", "La fecha de nacimiento no puede ser una fecha futura.");
                model.addAttribute("inscripcionId", inscripcionId);
                return "error";
            }
            
            LocalDate fechaAlta = LocalDate.now();

            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            boolean esMenor = fn.isAfter(hace18Anos);
            
            // Get existing members to check if there's a titular
            List<Socio> sociosExistentes = repo.findSociosByInscripcion(inscripcionId);
            boolean tieneTitular = sociosExistentes.stream().anyMatch(Socio::isEsTitular);
            
            if (esMenor) {
                // Minors can only be added to existing inscriptions with a titular
                if (!tieneTitular) {
                    model.addAttribute("error", "Los menores de edad solo pueden añadirse a inscripciones existentes con un titular adulto.");
                    return "error";
                }
                // Minors cannot be titular or have patron title
                esTitular = false;
                tituloPatron = false;
            } else {
                // Adults must be 18 or older
                if (fn.isAfter(hace18Anos)) {
                    model.addAttribute("error", "El socio debe ser mayor de 18 años para ser titular.");
                    return "error";
                }
            }

            Socio socio = new Socio(dni, nombre, apellidos, fn, direccion, fechaAlta, tituloPatron, esTitular, inscripcionId);
            int rows = repo.addSocio(socio);
            if (rows > 0) {
                if (tituloPatron) {
                    Patron patron = new Patron(dni, nombre, apellidos, fn, LocalDate.now(), "socio");
                    patronRepo.addPatron(patron);
                }
                
                actualizarPrecioInscripcion(inscripcionId);
                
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
            if (!validarFormatoDNI(dni)) {
                model.addAttribute("error", "DNI inválido. El formato debe ser 8 dígitos numéricos seguidos de una letra mayúscula (Ej: 12345678A)");
                model.addAttribute("inscripcionId", inscripcionId);
                return "error";
            }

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
            
            LocalDate hoy = LocalDate.now();
            if (fn.isAfter(hoy)) {
                model.addAttribute("error", "La fecha de nacimiento no puede ser una fecha futura.");
                model.addAttribute("inscripcionId", inscripcionId);
                return "error";
            }
            
            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            boolean esMenor = fn.isAfter(hace18Anos);
            
            if (esMenor) {
                // Minors cannot be titular or have patron title
                esTitular = false;
                tituloPatron = false;
            }
            
            Socio nuevo = new Socio(dni, nombre, apellidos, fn, direccion, LocalDate.now(), tituloPatron, esTitular, inscripcionId);
            int rows = repo.addSocio(nuevo);
            if (rows > 0) {
                if (tituloPatron) {
                    Patron patron = new Patron(dni, nombre, apellidos, fn, LocalDate.now(), "socio");
                    patronRepo.addPatron(patron);
                }
                
                actualizarPrecioInscripcion(inscripcionId);
                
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
                        LocalDate.now(),
                        "socio"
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
                        LocalDate.now(),
                        "socio"
                    );
                    patronRepo.addPatron(patron);
                } else {
                    // Actualizar datos del patrón existente
                    patronExistente.setNombre(nombre);
                    patronExistente.setApellidos(apellidos);
                    if (patronExistente.getTipo() == null) {
                        patronExistente.setTipo("socio");
                    }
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
                    if (patronExistente.getTipo() == null) {
                        patronExistente.setTipo("socio");
                    }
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
                .filter(s -> {
                    LocalDate hace18Anos = LocalDate.now().minusYears(18);
                    return s.getFechaNacimiento().isBefore(hace18Anos) || s.getFechaNacimiento().isEqual(hace18Anos);
                })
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
            @RequestParam(required = false) String accion,
            Model model
    ) {
        try {
            Socio socio = repo.findSocioByDni(dni);
            if (socio == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }

            Inscripcion inscripcion = repo.findInscripcionById(socio.getInscripcionId());
            
            if (inscripcion != null && "individual".equals(inscripcion.getTipo())) {
                // Borrar de tabla PATRON si tiene título
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                // Borrar socio
                int rows = repo.deleteSocio(dni);
                if (rows > 0) {
                    // Borrar inscripción
                    repo.deleteInscripcion(inscripcion.getInscripcionId());
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            if (inscripcion != null && "familiar".equals(inscripcion.getTipo()) && !socio.isEsTitular()) {
                // Borrar de tabla PATRON si tiene título
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                // Borrar socio
                int rows = repo.deleteSocio(dni);
                if (rows > 0) {
                    actualizarPrecioInscripcion(socio.getInscripcionId());
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            if (inscripcion != null && "familiar".equals(inscripcion.getTipo()) && socio.isEsTitular()) {
                // Obtener otros socios de la inscripción
                List<Socio> otrosSocios = repo.findSociosByInscripcion(socio.getInscripcionId())
                    .stream()
                    .filter(s -> !s.getDni().equals(dni))
                    .toList();
                
                // Check if there are only minors left
                LocalDate hace18Anos = LocalDate.now().minusYears(18);
                List<Socio> sociosMayores = otrosSocios.stream()
                    .filter(s -> s.getFechaNacimiento().isBefore(hace18Anos) || s.getFechaNacimiento().isEqual(hace18Anos))
                    .toList();
                
                // If there are only minors (no adults), delete all minors and the inscription
                if (sociosMayores.isEmpty() && !otrosSocios.isEmpty()) {
                    // Delete all minors
                    for (Socio menor : otrosSocios) {
                        if (menor.isTituloPatron()) {
                            patronRepo.deletePatron(menor.getDni());
                        }
                        repo.deleteSocio(menor.getDni());
                    }
                    // Delete the titular
                    if (socio.isTituloPatron()) {
                        patronRepo.deletePatron(dni);
                    }
                    repo.deleteSocio(dni);
                    // Delete the inscription
                    repo.deleteInscripcion(inscripcion.getInscripcionId());
                    return "redirect:/socios";
                }
                
                // Si no hay otros socios, borrar inscripción completa
                if (otrosSocios.isEmpty()) {
                    if (socio.isTituloPatron()) {
                        patronRepo.deletePatron(dni);
                    }
                    repo.deleteSocio(dni);
                    repo.deleteInscripcion(inscripcion.getInscripcionId());
                    return "redirect:/socios";
                }
                
                // Si hay otros socios adultos, debe proporcionar nuevo titular
                if (nuevoTitularDni == null || nuevoTitularDni.isBlank()) {
                    model.addAttribute("error", "Debe seleccionar un nuevo titular para la inscripción familiar.");
                    model.addAttribute("socio", socio);
                    model.addAttribute("inscripcion", inscripcion);
                    model.addAttribute("otrosSocios", sociosMayores);
                    return "socios/confirmar-borrado";
                }
                
                // Validar que el nuevo titular existe y es mayor de edad
                Socio nuevoTitular = repo.findSocioByDni(nuevoTitularDni);
                if (nuevoTitular == null) {
                    model.addAttribute("error", "El nuevo titular seleccionado no existe.");
                    return "error";
                }
                
                // Validar mayoría de edad
                if (nuevoTitular.getFechaNacimiento().isAfter(hace18Anos)) {
                    model.addAttribute("error", "El nuevo titular debe ser mayor de 18 años.");
                    model.addAttribute("socio", socio);
                    model.addAttribute("inscripcion", inscripcion);
                    model.addAttribute("otrosSocios", sociosMayores);
                    return "socios/confirmar-borrado";
                }
                
                // Asignar nuevo titular
                nuevoTitular.setEsTitular(true);
                repo.updateSocio(nuevoTitular);
                
                // Borrar de tabla PATRON si tiene título
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                
                // Finalmente, borrar al socio
                int rows = repo.deleteSocio(dni);
                if (rows > 0) {
                    actualizarPrecioInscripcion(socio.getInscripcionId());
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            if (socio.isTituloPatron()) {
                patronRepo.deletePatron(dni);
            }
            int rows = repo.deleteSocio(dni);
            if (rows > 0) {
                actualizarPrecioInscripcion(socio.getInscripcionId());
                return "redirect:/socios";
            } else {
                model.addAttribute("error", "No se pudo borrar el socio.");
                return "error";
            }
            
        } catch (Exception ex) {
            model.addAttribute("error", "Error al borrar socio: " + ex.getMessage());
            ex.printStackTrace();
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

    /**
     * Actualiza el precio de una inscripción según sus miembros.
     * Política de precios:
     * - Primer adulto (titular): 300€
     * - Segundo adulto o siguientes: 250€ cada uno
     * - Menores de edad: 100€ cada uno
     */
    private void actualizarPrecioInscripcion(int inscripcionId) {
        try {
            Inscripcion inscripcion = repo.findInscripcionById(inscripcionId);
            if (inscripcion == null) {
                return;
            }
            
            List<Socio> socios = repo.findSociosByInscripcion(inscripcionId);
            if (socios.isEmpty()) {
                return;
            }
            
            float precioTotal = 0;
            int numAdultos = 0;
            int numMenores = 0;
            
            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            
            for (Socio socio : socios) {
                boolean esMenor = socio.getFechaNacimiento().isAfter(hace18Anos);
                
                if (esMenor) {
                    numMenores++;
                } else {
                    numAdultos++;
                }
            }
            
            // Calculate price
            if (numAdultos > 0) {
                // First adult: 300€
                precioTotal += 300;
                // Additional adults: 250€ each
                if (numAdultos > 1) {
                    precioTotal += (numAdultos - 1) * 250;
                }
            }
            
            // Minors: 100€ each
            precioTotal += numMenores * 100;
            
            inscripcion.setCuota(precioTotal);
            repo.updateInscripcion(inscripcion);
            
        } catch (Exception e) {
            System.err.println("Error al actualizar precio de inscripción: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Valida el formato del DNI español.
     * Debe tener exactamente 8 dígitos numéricos seguidos de una letra mayúscula.
     * @param dni DNI a validar
     * @return true si el formato es válido, false en caso contrario
     */
    private boolean validarFormatoDNI(String dni) {
        if (dni == null || dni.isBlank()) {
            return false;
        }
        
        // Eliminar espacios y convertir a mayúsculas
        dni = dni.trim().toUpperCase();
        
        // Validar con expresión regular: 8 dígitos + 1 letra mayúscula
        return dni.matches("^\\d{8}[A-Z]$");
    }
}
