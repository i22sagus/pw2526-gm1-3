// ================================================================================
// ARCHIVO: SociosController.java
// PROPÓSITO: Controlador principal que gestiona todas las operaciones de socios
// FUNCIONALIDAD: Registro de socios, inscripciones (individual/familiar), edición,
//                eliminación, asignación de títulos de patrón, conversión de tipos,
//                cálculo automático de cuotas y validaciones complejas
// ================================================================================

package gm1_3.es.uco.pw.practica1.controller;

// Importaciones para manejo de fechas
import java.time.DateTimeException;
import java.time.LocalDate;
// Importaciones para trabajar con colecciones
import java.util.List;

// Importaciones de Spring Framework para controladores y respuestas HTTP
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

// Importaciones de clases de dominio
import gm1_3.es.uco.pw.practica1.model.domain.Inscripcion;
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
// Importaciones de repositorios
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;

// Anotación que marca esta clase como controlador Spring MVC
@Controller
public class SociosController {

    // Repositorio para acceder a datos de socios e inscripciones
    private final SocioInscripcionRepository repo;
    // Repositorio para acceder a datos de patrones
    private final PatronRepository patronRepo;

    /**
     * Constructor que inyecta las dependencias de los repositorios
     */
    public SociosController(SocioInscripcionRepository repo, PatronRepository patronRepo) {
        // Asigna el repositorio de socios e inscripciones
        this.repo = repo;
        // Asigna el repositorio de patrones
        this.patronRepo = patronRepo;
    }

    /**
     * Método que lista todos los socios registrados
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista con la lista de socios
     */
    @GetMapping("/socios")
    public String listarSocios(Model model) {
        // Obtiene todos los socios de la base de datos
        List<Socio> socios = repo.findAllSocios();
        // Añade los socios al modelo para que la vista pueda acceder a ellos
        model.addAttribute("socios", socios);
        // Devuelve la vista que muestra la lista de socios
        return "socios/list";
    }

    /**
     * Método que muestra el formulario para seleccionar el tipo de inscripción
     * @return nombre de la vista de selección
     */
    @GetMapping("/socios/inscribir")
    public String mostrarSeleccionTipoInscripcion() {
        // Devuelve la vista donde el usuario elige entre inscripción individual o familiar
        return "socios/seleccionar-tipo-inscripcion";
    }

    /**
     * Método que muestra el formulario para crear una nueva inscripción
     * @return nombre de la vista del formulario
     */
    @GetMapping("/socios/inscribir/nueva-inscripcion")
    public String mostrarFormularioNuevaInscripcion() {
        // Devuelve la vista del formulario para crear una nueva inscripción
        return "socios/nueva-inscripcion-form";
    }

    /**
     * Método POST que crea una nueva inscripción y muestra el formulario para el socio
     * Genera automáticamente un ID válido para la inscripción
     * @param tipo Tipo de inscripción (individual o familiar)
     * @param cuota Cuota inicial de la inscripción
     * @param model Modelo para pasar datos a la vista
     * @return redirección al formulario de datos del socio o página de error
     */
    @PostMapping("/socios/inscribir/nueva-inscripcion")
    public String crearInscripcionYMostrarFormularioSocio(
            @RequestParam String tipo,
            @RequestParam Float cuota,
            Model model
    ) {
        try {
            // Valida que el tipo de inscripción sea válido
            if (!tipo.equals("individual") && !tipo.equals("familiar")) {
                model.addAttribute("error", "Tipo de inscripción inválido.");
                return "error";
            }

            // Obtiene todas las inscripciones existentes
            List<Inscripcion> inscripciones = repo.findAllInscripciones();
            int nuevoId = 1;
            
            // Si hay inscripciones existentes, busca el primer ID disponible
            if (!inscripciones.isEmpty()) {
                // Crea un conjunto con todos los IDs existentes
                java.util.Set<Integer> idsExistentes = inscripciones.stream()
                    .map(Inscripcion::getInscripcionId)
                    .collect(java.util.stream.Collectors.toCollection(java.util.TreeSet::new));
                
                // Busca el primer hueco disponible
                for (int i = 1; i <= idsExistentes.size() + 1; i++) {
                    if (!idsExistentes.contains(i)) {
                        nuevoId = i;
                        break;
                    }
                }
            }

            // Obtiene la fecha actual como fecha de creación de la inscripción
            LocalDate fechaCreacion = LocalDate.now();
            // Crea un nuevo objeto Inscripcion
            Inscripcion nuevaInscripcion = new Inscripcion(nuevoId, tipo, cuota, fechaCreacion);
            
            // Inserta la nueva inscripción en la base de datos
            int rows = repo.addInscripcion(nuevaInscripcion);
            // Si la inserción fue exitosa
            if (rows > 0) {
                // Redirige al formulario de datos del socio con el ID de la inscripción
                return "redirect:/socios/inscribir/con-inscripcion?inscripcionId=" + nuevoId;
            } else {
                model.addAttribute("error", "No se pudo crear la inscripción.");
                return "error";
            }
        } catch (Exception ex) {
            // Si ocurre algún error, muestra un mensaje de error
            model.addAttribute("error", "Error al crear inscripción: " + ex.getMessage());
            return "error";
        }
    }

    /**
     * Método que muestra las inscripciones existentes para seleccionar una
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista de selección
     */
    @GetMapping("/socios/inscribir/seleccionar-inscripcion")
    public String mostrarSeleccionInscripcionExistente(Model model) {
        // Obtiene todas las inscripciones existentes
        List<Inscripcion> inscripciones = repo.findAllInscripciones();
        // Añade las inscripciones al modelo
        model.addAttribute("inscripciones", inscripciones);
        // Añade el repositorio al modelo para acceso desde la vista
        model.addAttribute("repo", repo);
        // Devuelve la vista de selección
        return "socios/seleccionar-inscripcion-existente";
    }

    /**
     * Método que muestra el formulario para ingresar datos de un nuevo socio
     * Valida que la inscripción sea del tipo correcto
     * @param inscripcionId ID de la inscripción a la que se añadirá el socio
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista del formulario
     */
    @GetMapping("/socios/inscribir/con-inscripcion")
    public String mostrarFormularioDatosSocio(
            @RequestParam Integer inscripcionId,
            Model model
    ) {
        // Busca la inscripción por su ID
        Inscripcion inscripcion = repo.findInscripcionById(inscripcionId);
        // Si no existe la inscripción, muestra error
        if (inscripcion == null) {
            model.addAttribute("error", "Inscripción no encontrada: " + inscripcionId);
            return "error";
        }
        
        // Si la inscripción es individual, verifica que no tenga ya un socio
        if ("individual".equals(inscripcion.getTipo())) {
            // Cuenta cuántos socios tiene la inscripción
            int numSocios = repo.countSociosByInscripcion(inscripcionId);
            // Si ya tiene un socio, muestra un error
            if (numSocios >= 1) {
                model.addAttribute("error", "Las inscripciones individuales no pueden tener más de 1 socio. Por favor, convierta la inscripción a familiar primero.");
                return "error";
            }
        }
        
        // Obtiene los socios existentes de esta inscripción
        List<Socio> sociosExistentes = repo.findSociosByInscripcion(inscripcionId);
        // Verifica si ya hay un socio titular
        boolean tieneTitular = sociosExistentes.stream().anyMatch(Socio::isEsTitular);
        
        // Añade el ID de la inscripción al modelo
        model.addAttribute("inscripcionId", inscripcionId);
        // Añade si tiene titular
        model.addAttribute("tieneTitular", tieneTitular);
        // Añade el número de socios existentes
        model.addAttribute("numSociosExistentes", sociosExistentes.size());
        
        // Devuelve la vista del formulario
        return "socios/datos-socio-form";
    }

    /**
     * Método POST que guarda un nuevo socio en la base de datos
     * Realiza validaciones complejas y puede crear automáticamente un patrón si tiene título
     * @param dni DNI del socio
     * @param nombre Nombre del socio
     * @param apellidos Apellidos del socio
     * @param fechaNacimiento Fecha de nacimiento en formato yyyy-MM-dd
     * @param direccion Dirección del socio
     * @param tituloPatron Si el socio tiene título de patrón
     * @param esTitular Si es el titular de la inscripción (solo válido para mayores)
     * @param inscripcionId ID de la inscripción
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de socios o página de error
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
            // Valida que el DNI tenga el formato correcto (8 dígitos + 1 letra)
            if (!validarFormatoDNI(dni)) {
                model.addAttribute("error", "DNI inválido. El formato debe ser 8 dígitos numéricos seguidos de una letra mayúscula (Ej: 12345678A)");
                model.addAttribute("inscripcionId", inscripcionId);
                return "error";
            }

            // Busca si ya existe un socio con ese DNI
            Socio existente = repo.findSocioByDni(dni);
            // Si existe, muestra un error
            if (existente != null) {
                model.addAttribute("error", "Ya existe un socio registrado con el DNI: " + dni);
                return "error";
            }

            // Busca la inscripción
            Inscripcion inscripcion = repo.findInscripcionById(inscripcionId);
            // Si no existe, muestra error
            if (inscripcion == null) {
                model.addAttribute("error", "Inscripción no encontrada: " + inscripcionId);
                return "error";
            }

            // Convierte la fecha de nacimiento del formato string a LocalDate
            LocalDate fn = LocalDate.parse(fechaNacimiento);
            
            // Valida que la fecha de nacimiento no sea futura
            LocalDate hoy = LocalDate.now();
            if (fn.isAfter(hoy)) {
                model.addAttribute("error", "La fecha de nacimiento no puede ser una fecha futura.");
                model.addAttribute("inscripcionId", inscripcionId);
                return "error";
            }
            
            // Obtiene la fecha actual como fecha de alta
            LocalDate fechaAlta = LocalDate.now();

            // Calcula si es menor de edad (menos de 18 años)
            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            boolean esMenor = fn.isAfter(hace18Anos);
            
            // Obtiene los socios existentes de la inscripción
            List<Socio> sociosExistentes = repo.findSociosByInscripcion(inscripcionId);
            // Verifica si hay un titular
            boolean tieneTitular = sociosExistentes.stream().anyMatch(Socio::isEsTitular);
            
            // Si es menor de edad
            if (esMenor) {
                // Solo puede ser miembro familiar si hay un titular adulto
                if (!tieneTitular) {
                    model.addAttribute("error", "Los menores de edad solo pueden añadirse a inscripciones existentes con un titular adulto.");
                    return "error";
                }
                // Un menor no puede ser titular ni tener título de patrón
                esTitular = false;
                tituloPatron = false;
            } else {
                // Si es mayor pero se calcula que todavía no tiene 18, muestra error
                if (fn.isAfter(hace18Anos)) {
                    model.addAttribute("error", "El socio debe ser mayor de 18 años para ser titular.");
                    return "error";
                }
            }

            // Crea un nuevo objeto Socio con todos los datos
            Socio socio = new Socio(dni, nombre, apellidos, fn, direccion, fechaAlta, tituloPatron, esTitular, inscripcionId);
            // Inserta el socio en la base de datos
            int rows = repo.addSocio(socio);
            // Si la inserción fue exitosa
            if (rows > 0) {
                // Si tiene título de patrón, lo añade también a la tabla PATRON
                if (tituloPatron) {
                    Patron patron = new Patron(dni, nombre, apellidos, fn, LocalDate.now(), "socio");
                    patronRepo.addPatron(patron);
                }
                
                // Actualiza el precio de la inscripción según el número y tipo de socios
                actualizarPrecioInscripcion(inscripcionId);
                
                // Redirige a la lista de socios
                return "redirect:/socios";
            } else {
                model.addAttribute("error", "No se pudo insertar el socio en la base de datos.");
                return "error";
            }
        } catch (DateTimeException dte) {
            // Si el formato de fecha es inválido
            model.addAttribute("error", "Formato de fecha inválido. Use yyyy-MM-dd.");
            return "error";
        } catch (Exception ex) {
            // Si ocurre cualquier otra excepción
            model.addAttribute("error", "Error al insertar socio: " + ex.getMessage());
            return "error";
        }
    }

    /**
     * Método que muestra el formulario para ampliar una inscripción (añadir miembros)
     * @param id ID de la inscripción a ampliar
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista
     */
    @GetMapping("/inscripciones/{id}/ampliar")
    public String mostrarAmpliarInscripcion(@PathVariable int id, Model model) {
        // Añade el ID de la inscripción al modelo
        model.addAttribute("inscripcionId", id);
        // Devuelve la vista para ampliar la inscripción
        return "inscripciones/ampliar";
    }

    /**
     * Método POST que añade un nuevo miembro a una inscripción familiar
     * @param inscripcionId ID de la inscripción
     * @param dni DNI del nuevo miembro
     * @param nombre Nombre del nuevo miembro
     * @param apellidos Apellidos del nuevo miembro
     * @param fechaNacimiento Fecha de nacimiento
     * @param direccion Dirección del nuevo miembro
     * @param esTitular Si va a ser titular (no válido para menores)
     * @param tituloPatron Si tiene título de patrón
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de inscripciones o página de error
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
            // Valida el formato del DNI
            if (!validarFormatoDNI(dni)) {
                model.addAttribute("error", "DNI inválido. El formato debe ser 8 dígitos numéricos seguidos de una letra mayúscula (Ej: 12345678A)");
                model.addAttribute("inscripcionId", inscripcionId);
                return "error";
            }

            // Verifica que el socio no exista ya
            Socio existente = repo.findSocioByDni(dni);
            if (existente != null) {
                model.addAttribute("error", "Ya existe un socio registrado con el DNI: " + dni);
                return "error";
            }

            // Busca la inscripción
            Inscripcion ins = repo.findInscripcionById(inscripcionId);
            if (ins == null) {
                model.addAttribute("error", "Inscripción no encontrada: " + inscripcionId);
                return "error";
            }
            
            // Convierte la fecha de nacimiento
            LocalDate fn = LocalDate.parse(fechaNacimiento);
            
            // Valida que la fecha de nacimiento no sea futura
            LocalDate hoy = LocalDate.now();
            if (fn.isAfter(hoy)) {
                model.addAttribute("error", "La fecha de nacimiento no puede ser una fecha futura.");
                model.addAttribute("inscripcionId", inscripcionId);
                return "error";
            }
            
            // Calcula la edad
            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            boolean esMenor = fn.isAfter(hace18Anos);
            
            // Si es menor, no puede ser titular ni tener título de patrón
            if (esMenor) {
                esTitular = false;
                tituloPatron = false;
            }
            
            // Crea el nuevo socio
            Socio nuevo = new Socio(dni, nombre, apellidos, fn, direccion, LocalDate.now(), tituloPatron, esTitular, inscripcionId);
            // Inserta el nuevo socio
            int rows = repo.addSocio(nuevo);
            // Si fue exitoso
            if (rows > 0) {
                // Si tiene título de patrón, lo crea en la tabla PATRON
                if (tituloPatron) {
                    Patron patron = new Patron(dni, nombre, apellidos, fn, LocalDate.now(), "socio");
                    patronRepo.addPatron(patron);
                }
                
                // Actualiza el precio de la inscripción
                actualizarPrecioInscripcion(inscripcionId);
                
                // Redirige a la lista de inscripciones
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
     * Método que muestra el formulario para asignar título de patrón a un socio
     * @param dni DNI del socio
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista
     */
    @GetMapping("/socios/{dni}/titulo")
    public String mostrarTituloPatron(@PathVariable String dni, Model model) {
        // Busca el socio
        Socio s = repo.findSocioByDni(dni);
        // Si no existe, muestra error
        if (s == null) {
            model.addAttribute("error", "Socio no encontrado: " + dni);
            return "error";
        }
        // Añade el socio al modelo
        model.addAttribute("socio", s);
        // Devuelve la vista
        return "socios/titulo-patron";
    }

    /**
     * Método POST que asigna o quita el título de patrón a un socio
     * @param dni DNI del socio
     * @param tieneTitulo Si debe tener título de patrón
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de socios o página de error
     */
    @PostMapping("/socios/{dni}/titulo")
    public String incorporarTituloPatron(
            @PathVariable String dni,
            @RequestParam(defaultValue = "false") boolean tieneTitulo,
            Model model
    ) {
        try {
            // Busca el socio
            Socio s = repo.findSocioByDni(dni);
            if (s == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }
            
            // Si tiene que tener título y no lo tiene
            if (tieneTitulo && !s.isTituloPatron()) {
                // Verifica que no exista ya como patrón
                Patron patronExistente = patronRepo.findByDni(dni);
                if (patronExistente == null) {
                    // Crea un nuevo patrón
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
            // Si no debe tener título pero lo tiene
            else if (!tieneTitulo && s.isTituloPatron()) {
                // Elimina el patrón
                patronRepo.deletePatron(dni);
            }
            
            // Actualiza el socio con el nuevo estado
            s.setTituloPatron(tieneTitulo);
            // Guarda los cambios
            int rows = repo.updateSocio(s);
            // Si fue exitoso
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
     * Método GET que busca un socio por DNI
     * @param dni DNI del socio a buscar (opcional)
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista de búsqueda
     */
    @GetMapping("/socios/buscar")
    public String buscarSocio(@RequestParam(required = false) String dni, Model model) {
        // Si se proporcionó un DNI
        if (dni != null && !dni.isBlank()) {
            // Elimina espacios en blanco
            dni = dni.trim();
            try {
                // Busca el socio
                Socio s = repo.findSocioByDni(dni);
                // Si lo encuentra, lo añade al modelo
                if (s != null) {
                    model.addAttribute("socio", s);
                } else {
                    // Si no lo encuentra, muestra un error
                    model.addAttribute("error", "No se encontró ningún socio con DNI: " + dni);
                }
            } catch (Exception e) {
                // Si ocurre algún error
                model.addAttribute("error", "Error al buscar el socio: " + e.getMessage());
            }
        }
        // Devuelve la vista de búsqueda
        return "socios/findSocioByDni";
    }

    /**
     * Método que muestra el formulario para editar un socio
     * @param dni DNI del socio a editar
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista
     */
    @GetMapping("/socios/{dni}/editar")
    public String mostrarFormularioEditar(@PathVariable String dni, Model model) {
        // Busca el socio
        Socio socio = repo.findSocioByDni(dni);
        // Si no existe, muestra error
        if (socio == null) {
            model.addAttribute("error", "Socio no encontrado: " + dni);
            return "error";
        }
        // Añade el socio al modelo
        model.addAttribute("socio", socio);
        // Devuelve la vista de edición
        return "socios/editar";
    }

    /**
     * Método POST que guarda los cambios en un socio
     * Puede crear o actualizar el patrón si es necesario
     * @param dni DNI del socio
     * @param nombre Nuevo nombre
     * @param apellidos Nuevos apellidos
     * @param direccion Nueva dirección
     * @param tituloPatron Si tendrá título de patrón
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista o página de error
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
            // Busca el socio
            Socio socio = repo.findSocioByDni(dni);
            if (socio == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }

            // Si debe tener título de patrón y no lo tiene
            if (tituloPatron && !socio.isTituloPatron()) {
                // Verifica si ya existe como patrón
                Patron patronExistente = patronRepo.findByDni(dni);
                if (patronExistente == null) {
                    // Lo crea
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
                    // Si existe, lo actualiza con los nuevos datos
                    patronExistente.setNombre(nombre);
                    patronExistente.setApellidos(apellidos);
                    if (patronExistente.getTipo() == null) {
                        patronExistente.setTipo("socio");
                    }
                    patronRepo.updatePatron(patronExistente);
                }
            } 
            // Si no debe tener título pero lo tiene
            else if (!tituloPatron && socio.isTituloPatron()) {
                // Lo elimina
                patronRepo.deletePatron(dni);
            } 
            // Si debe tener y ya tiene
            else if (tituloPatron && socio.isTituloPatron()) {
                // Lo actualiza con los nuevos datos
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

            // Actualiza los datos del socio
            socio.setNombre(nombre);
            socio.setApellidos(apellidos);
            socio.setDireccion(direccion);
            socio.setTituloPatron(tituloPatron);

            // Guarda los cambios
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
     * Método que muestra la pantalla de confirmación antes de borrar un socio
     * Valida si se necesita cambiar el titular en inscripciones familiares
     * @param dni DNI del socio a borrar
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista
     */
    @GetMapping("/socios/{dni}/borrar")
    public String mostrarConfirmacionBorrado(@PathVariable String dni, Model model) {
        // Busca el socio
        Socio socio = repo.findSocioByDni(dni);
        if (socio == null) {
            model.addAttribute("error", "Socio no encontrado: " + dni);
            return "error";
        }
        
        // Busca la inscripción del socio
        Inscripcion inscripcion = repo.findInscripcionById(socio.getInscripcionId());
        // Añade el socio y la inscripción al modelo
        model.addAttribute("socio", socio);
        model.addAttribute("inscripcion", inscripcion);
        
        // Si es una inscripción familiar y el socio es titular
        if (inscripcion != null && "familiar".equals(inscripcion.getTipo()) && socio.isEsTitular()) {
            // Busca otros socios mayores de edad para poder ser nuevo titular
            List<Socio> otrosSocios = repo.findSociosByInscripcion(socio.getInscripcionId())
                .stream()
                .filter(s -> !s.getDni().equals(dni))
                .filter(s -> {
                    LocalDate hace18Anos = LocalDate.now().minusYears(18);
                    return s.getFechaNacimiento().isBefore(hace18Anos) || s.getFechaNacimiento().isEqual(hace18Anos);
                })
                .toList();
            // Añade los otros socios al modelo
            model.addAttribute("otrosSocios", otrosSocios);
        }
        
        // Devuelve la vista de confirmación
        return "socios/confirmar-borrado";
    }

    /**
     * Método POST que realiza el borrado de un socio
     * Maneja múltiples escenarios: individual, familiar simple, familiar con cambio de titular
     * @param dni DNI del socio a borrar
     * @param nuevoTitularDni DNI del nuevo titular (si es necesario)
     * @param accion Acción a realizar
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de socios o página de error
     */
    @PostMapping("/socios/{dni}/borrar")
    public String borrarSocio(
            @PathVariable String dni,
            @RequestParam(required = false) String nuevoTitularDni,
            @RequestParam(required = false) String accion,
            Model model
    ) {
        try {
            // Busca el socio a borrar
            Socio socio = repo.findSocioByDni(dni);
            if (socio == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }

            // Busca la inscripción
            Inscripcion inscripcion = repo.findInscripcionById(socio.getInscripcionId());
            
            // CASO 1: Inscripción individual
            if (inscripcion != null && "individual".equals(inscripcion.getTipo())) {
                // Si tiene título de patrón, lo elimina de PATRON
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                // Elimina el socio
                int rows = repo.deleteSocio(dni);
                if (rows > 0) {
                    // Elimina también la inscripción ya que no tiene socios
                    repo.deleteInscripcion(inscripcion.getInscripcionId());
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            // CASO 2: Inscripción familiar y el socio NO es titular
            if (inscripcion != null && "familiar".equals(inscripcion.getTipo()) && !socio.isEsTitular()) {
                // Si tiene título de patrón, lo elimina
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                // Elimina el socio
                int rows = repo.deleteSocio(dni);
                if (rows > 0) {
                    // Actualiza el precio de la inscripción
                    actualizarPrecioInscripcion(socio.getInscripcionId());
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            // CASO 3: Inscripción familiar y el socio ES titular
            if (inscripcion != null && "familiar".equals(inscripcion.getTipo()) && socio.isEsTitular()) {
                // Obtiene los otros socios
                List<Socio> otrosSocios = repo.findSociosByInscripcion(socio.getInscripcionId())
                    .stream()
                    .filter(s -> !s.getDni().equals(dni))
                    .toList();
                
                // Busca socios mayores de edad
                LocalDate hace18Anos = LocalDate.now().minusYears(18);
                List<Socio> sociosMayores = otrosSocios.stream()
                    .filter(s -> s.getFechaNacimiento().isBefore(hace18Anos) || s.getFechaNacimiento().isEqual(hace18Anos))
                    .toList();
                
                // Si no hay mayores y hay menores, elimina todo
                if (sociosMayores.isEmpty() && !otrosSocios.isEmpty()) {
                    for (Socio menor : otrosSocios) {
                        if (menor.isTituloPatron()) {
                            patronRepo.deletePatron(menor.getDni());
                        }
                        repo.deleteSocio(menor.getDni());
                    }
                    if (socio.isTituloPatron()) {
                        patronRepo.deletePatron(dni);
                    }
                    repo.deleteSocio(dni);
                    repo.deleteInscripcion(inscripcion.getInscripcionId());
                    return "redirect:/socios";
                }
                
                // Si no hay otros socios, elimina solo el titular
                if (otrosSocios.isEmpty()) {
                    if (socio.isTituloPatron()) {
                        patronRepo.deletePatron(dni);
                    }
                    repo.deleteSocio(dni);
                    repo.deleteInscripcion(inscripcion.getInscripcionId());
                    return "redirect:/socios";
                }
                
                // Si no se selecciona nuevo titular, muestra error
                if (nuevoTitularDni == null || nuevoTitularDni.isBlank()) {
                    model.addAttribute("error", "Debe seleccionar un nuevo titular para la inscripción familiar.");
                    model.addAttribute("socio", socio);
                    model.addAttribute("inscripcion", inscripcion);
                    model.addAttribute("otrosSocios", sociosMayores);
                    return "socios/confirmar-borrado";
                }
                
                // Busca el nuevo titular
                Socio nuevoTitular = repo.findSocioByDni(nuevoTitularDni);
                if (nuevoTitular == null) {
                    model.addAttribute("error", "El nuevo titular seleccionado no existe.");
                    return "error";
                }
                
                // Valida que sea mayor de edad
                if (nuevoTitular.getFechaNacimiento().isAfter(hace18Anos)) {
                    model.addAttribute("error", "El nuevo titular debe ser mayor de 18 años.");
                    model.addAttribute("socio", socio);
                    model.addAttribute("inscripcion", inscripcion);
                    model.addAttribute("otrosSocios", sociosMayores);
                    return "socios/confirmar-borrado";
                }
                
                // Asigna el nuevo titular
                nuevoTitular.setEsTitular(true);
                repo.updateSocio(nuevoTitular);
                
                // Elimina el patrón si lo tiene
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                
                // Elimina el socio
                int rows = repo.deleteSocio(dni);
                if (rows > 0) {
                    // Actualiza el precio de la inscripción
                    actualizarPrecioInscripcion(socio.getInscripcionId());
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            // Si llegamos aquí, elimina el socio de forma general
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

    /**
     * Endpoint API que retorna la lista de todos los socios en formato JSON
     * @return Lista de socios
     */
    @GetMapping(value = "/api/socios", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Socio> apiListarSocios() {
        // Obtiene todos los socios de la base de datos
        return repo.findAllSocios();
    }

    /**
     * Endpoint API que retorna la lista de todas las inscripciones en formato JSON
     * @return Lista de inscripciones
     */
    @GetMapping(value = "/api/inscripciones", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Inscripcion> apiListarInscripciones() {
        // Obtiene todas las inscripciones de la base de datos
        return repo.findAllInscripciones();
    }

    /**
     * Endpoint API que retorna un socio específico en formato JSON
     * @param dni DNI del socio a buscar
     * @return ResponseEntity con el socio o error 404 si no existe
     */
    @GetMapping(value = "/api/socios/{dni}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> apiGetSocio(@PathVariable String dni) {
        // Busca el socio por su DNI
        Socio s = repo.findSocioByDni(dni);
        // Si no existe, devuelve error 404
        if (s == null) return ResponseEntity.notFound().build();
        // Si existe, devuelve el socio en formato JSON
        return ResponseEntity.ok(s);
    }

    /**
     * Método POST que convierte una inscripción individual a familiar
     * Permite añadir más miembros a la inscripción
     * @param id ID de la inscripción a convertir
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de inscripciones o página de error
     */
    @PostMapping("/inscripciones/{id}/convertir-familiar")
    public String convertirAFamiliar(@PathVariable int id, Model model) {
        try {
            // Busca la inscripción
            Inscripcion inscripcion = repo.findInscripcionById(id);
            if (inscripcion == null) {
                model.addAttribute("error", "Inscripción no encontrada: " + id);
                return "error";
            }
            
            // Verifica que sea individual
            if (!"individual".equals(inscripcion.getTipo())) {
                model.addAttribute("error", "La inscripción ya es de tipo familiar.");
                return "error";
            }
            
            // Cambia el tipo a familiar
            inscripcion.setTipo("familiar");
            // Guarda los cambios
            int rows = repo.updateInscripcion(inscripcion);
            
            // Si fue exitoso
            if (rows > 0) {
                // Redirige a la selección de inscripción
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
     * Método privado que actualiza automáticamente el precio de una inscripción
     * Calcula el precio según el número y tipo de socios (adultos/menores)
     * Adultos: 300€ el primero, 250€ los siguientes
     * Menores: 100€ cada uno
     * @param inscripcionId ID de la inscripción a actualizar
     */
    private void actualizarPrecioInscripcion(int inscripcionId) {
        try {
            // Busca la inscripción
            Inscripcion inscripcion = repo.findInscripcionById(inscripcionId);
            if (inscripcion == null) {
                return;
            }
            
            // Obtiene todos los socios de la inscripción
            List<Socio> socios = repo.findSociosByInscripcion(inscripcionId);
            if (socios.isEmpty()) {
                return;
            }
            
            // Variables para almacenar el precio total y contadores
            float precioTotal = 0;
            int numAdultos = 0;
            int numMenores = 0;
            
            // Calcula la fecha de hace 18 años para determinar mayoría de edad
            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            
            // Itera sobre cada socio para clasificarlos
            for (Socio socio : socios) {
                // Determina si es menor de edad
                boolean esMenor = socio.getFechaNacimiento().isAfter(hace18Anos);
                
                // Incrementa el contador correspondiente
                if (esMenor) {
                    numMenores++;
                } else {
                    numAdultos++;
                }
            }
            
            // Calcula el precio según el número de adultos
            if (numAdultos > 0) {
                // El primer adulto cuesta 300€
                precioTotal += 300;
                // Los adultos adicionales cuestan 250€ cada uno
                if (numAdultos > 1) {
                    precioTotal += (numAdultos - 1) * 250;
                }
            }
            
            // Añade el precio de los menores (100€ cada uno)
            precioTotal += numMenores * 100;
            
            // Actualiza la cuota de la inscripción
            inscripcion.setCuota(precioTotal);
            // Guarda los cambios en la base de datos
            repo.updateInscripcion(inscripcion);
            
        } catch (Exception e) {
            // Si ocurre algún error, lo imprime en la consola
            System.err.println("Error al actualizar precio de inscripción: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método privado que valida el formato del DNI
     * El formato válido es: 8 dígitos numéricos seguidos de 1 letra mayúscula
     * Ejemplo: 12345678A
     * @param dni DNI a validar
     * @return true si el formato es válido, false si no
     */
    private boolean validarFormatoDNI(String dni) {
        // Si el DNI es null o está vacío, no es válido
        if (dni == null || dni.isBlank()) {
            return false;
        }
        
        // Elimina espacios en blanco y convierte a mayúsculas
        dni = dni.trim().toUpperCase();
        
        // Valida que cumpla con el patrón: 8 dígitos + 1 letra mayúscula
        return dni.matches("^\\d{8}[A-Z]$");
    }
}
