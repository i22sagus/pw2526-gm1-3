// ================================================================================
// ARCHIVO: SociosController.java
// PROPÓSITO: Controlador que gestiona operaciones de socios (sin inscripciones)
// FUNCIONALIDAD: Listado, búsqueda, edición, borrado de socios, título de patrón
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
import gm1_3.es.uco.pw.practica1.model.repository.SocioRepository;
import gm1_3.es.uco.pw.practica1.model.repository.InscripcionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;

// Anotación que marca esta clase como controlador Spring MVC
@Controller
public class SociosController {

    // Repositorios para acceder a datos
    private final SocioRepository socioRepo;
    private final InscripcionRepository inscripcionRepo;
    private final PatronRepository patronRepo;
    private final InscripcionesController inscripcionesController;

    /**
     * Constructor que inyecta las dependencias de los repositorios
     */
    public SociosController(SocioRepository socioRepo, InscripcionRepository inscripcionRepo,
                           PatronRepository patronRepo, InscripcionesController inscripcionesController) {
        this.socioRepo = socioRepo;
        this.inscripcionRepo = inscripcionRepo;
        this.patronRepo = patronRepo;
        this.inscripcionesController = inscripcionesController;
    }

    // ================================================================================
    // LISTADO Y BÚSQUEDA DE SOCIOS
    // ================================================================================

    /**
     * Método que lista todos los socios registrados
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista con la lista de socios
     */
    @GetMapping("/socios")
    public String listarSocios(Model model) {
        // Obtiene todos los socios de la base de datos
        // Usa el repositorio separado de socios
        List<Socio> socios = socioRepo.findAllSocios();
        // Añade los socios al modelo para que la vista pueda acceder a ellos
        model.addAttribute("socios", socios);
        // Devuelve la vista que muestra la lista de socios
        return "socios/list";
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
                // Usa el repositorio separado de socios
                Socio s = socioRepo.findSocioByDni(dni);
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

    // ================================================================================
    // TÍTULO DE PATRÓN
    // ================================================================================

    /**
     * Método que muestra el formulario para asignar título de patrón a un socio
     * @param dni DNI del socio
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista
     */
    @GetMapping("/socios/{dni}/titulo")
    public String mostrarTituloPatron(@PathVariable String dni, Model model) {
        // Busca el socio
        // Usa el repositorio separado de socios
        Socio s = socioRepo.findSocioByDni(dni);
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
            // Usa el repositorio separado de socios
            Socio s = socioRepo.findSocioByDni(dni);
            if (s == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }
            
            // Si tiene que tener título y no lo tiene
            if (tieneTitulo && !s.isTituloPatron()) {
                // Verifica que no exista ya como patrón
                // Usa el método existsPatronByDni del patronRepo
                if (!patronRepo.existsPatronByDni(dni)) {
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
            // Usa el repositorio separado de socios
            int rows = socioRepo.updateSocio(s);
            // Si fue exitoso
            if (rows > 0) {
                return "redirect:/socios";
            } else {
                model.addAttribute("error", "No se pudo actualizar el socio.");
                return "error";
            }
        } catch (Exception ex) {
            model.addAttribute("error", "Error al actualizar socio: " + ex.getMessage());
            ex.printStackTrace();
            return "error";
        }
    }

    // ================================================================================
    // EDICIÓN DE SOCIOS
    // ================================================================================

    /**
     * Método que muestra el formulario para editar un socio
     * @param dni DNI del socio a editar
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista
     */
    @GetMapping("/socios/{dni}/editar")
    public String mostrarFormularioEditar(@PathVariable String dni, Model model) {
        // Busca el socio
        // Usa el repositorio separado de socios
        Socio socio = socioRepo.findSocioByDni(dni);
        // Si no existe, muestra error
        if (socio == null) {
            model.addAttribute("error", "Socio no encontrado con DNI: " + dni);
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
     * @param fechaNacimiento Fecha de nacimiento del socio
     * @param direccion Nueva dirección
     * @param tituloPatron Si tendrá título de patrón
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista o página de error
     */
    @PostMapping("/socios/{dni}/editar")
    public String editarSocio(
            @PathVariable String dni,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String fechaNacimiento,
            @RequestParam String direccion,
            @RequestParam(defaultValue = "false") boolean tituloPatron,
            Model model
    ) {
        try {
            // Busca el socio
            // Usa el repositorio separado de socios
            Socio socio = socioRepo.findSocioByDni(dni);
            if (socio == null) {
                model.addAttribute("error", "Socio no encontrado con DNI: " + dni);
                return "error";
            }

            // Se actualizó la lógica para manejar la fecha de nacimiento y la relación con el patrón
            LocalDate fn = LocalDate.parse(fechaNacimiento);
            
            socio.setNombre(nombre);
            socio.setApellidos(apellidos);
            socio.setFechaNacimiento(fn);
            socio.setDireccion(direccion);
            
            boolean teniaPatron = socio.isTituloPatron();
            socio.setTituloPatron(tituloPatron);
            
            // Usa el repositorio separado de socios
            int rows = socioRepo.updateSocio(socio);
            if (rows > 0) {
                if (tituloPatron && !teniaPatron) {
                    // Usa el método existsPatronByDni del patronRepo
                    if (!patronRepo.existsPatronByDni(dni)) {
                        Patron patron = new Patron(dni, nombre, apellidos, fn, LocalDate.now(), "socio");
                        patronRepo.addPatron(patron);
                    }
                }
                // Se eliminó la lógica de eliminar patrón, ya que se maneja en la eliminación del socio
                return "redirect:/socios";
            } else {
                model.addAttribute("error", "No se pudo actualizar el socio.");
                return "error";
            }
        } catch (DateTimeException dte) {
            model.addAttribute("error", "Formato de fecha inválido. Use yyyy-MM-dd.");
            return "error";
        } catch (Exception ex) {
            model.addAttribute("error", "Error al editar socio: " + ex.getMessage());
            return "error";
        }
    }

    // ================================================================================
    // BORRADO DE SOCIOS
    // ================================================================================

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
        // Usa el repositorio separado de socios
        Socio socio = socioRepo.findSocioByDni(dni);
        if (socio == null) {
            model.addAttribute("error", "Socio no encontrado: " + dni);
            return "error";
        }
        
        // Busca la inscripción del socio
        Inscripcion inscripcion = inscripcionRepo.findInscripcionById(socio.getInscripcionId());
        // Añade el socio y la inscripción al modelo
        model.addAttribute("socio", socio);
        model.addAttribute("inscripcion", inscripcion);
        
        // Si es una inscripción familiar y el socio es titular
        if (inscripcion != null && "familiar".equals(inscripcion.getTipo()) && socio.isEsTitular()) {
            // Busca otros socios mayores de edad para poder ser nuevo titular
            // Usa el repositorio separado de socios
            List<Socio> otrosSocios = socioRepo.findSociosByInscripcion(socio.getInscripcionId())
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
            // Usa el repositorio separado de socios
            Socio socio = socioRepo.findSocioByDni(dni);
            if (socio == null) {
                model.addAttribute("error", "Socio no encontrado: " + dni);
                return "error";
            }

            // Busca la inscripción
            Inscripcion inscripcion = inscripcionRepo.findInscripcionById(socio.getInscripcionId());
            
            // CASO 1: Inscripción individual
            if (inscripcion != null && "individual".equals(inscripcion.getTipo())) {
                // Si tiene título de patrón, lo elimina de PATRON
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                // Elimina el socio
                // Usa el repositorio separado de socios
                int rows = socioRepo.deleteSocio(dni);
                if (rows > 0) {
                    // Elimina también la inscripción ya que no tiene socios
                    inscripcionRepo.deleteInscripcion(inscripcion.getInscripcionId());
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
                // Usa el repositorio separado de socios
                int rows = socioRepo.deleteSocio(dni);
                if (rows > 0) {
                    inscripcionesController.actualizarPrecioInscripcion(inscripcion.getInscripcionId());
                    return "redirect:/socios";
                } else {
                    model.addAttribute("error", "No se pudo borrar el socio.");
                    return "error";
                }
            }
            
            // CASO 3: Inscripción familiar y el socio ES titular
            if (inscripcion != null && "familiar".equals(inscripcion.getTipo()) && socio.isEsTitular()) {
                // Obtiene los otros socios
                // Usa el repositorio separado de socios
                List<Socio> otrosSocios = socioRepo.findSociosByInscripcion(socio.getInscripcionId())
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
                        // Usa el repositorio separado de socios
                        socioRepo.deleteSocio(menor.getDni());
                    }
                    if (socio.isTituloPatron()) {
                        patronRepo.deletePatron(dni);
                    }
                    // Usa el repositorio separado de socios
                    socioRepo.deleteSocio(dni);
                    inscripcionRepo.deleteInscripcion(inscripcion.getInscripcionId());
                    return "redirect:/socios";
                }
                
                // Si no hay otros socios, elimina solo el titular
                if (otrosSocios.isEmpty()) {
                    if (socio.isTituloPatron()) {
                        patronRepo.deletePatron(dni);
                    }
                    // Usa el repositorio separado de socios
                    socioRepo.deleteSocio(dni);
                    inscripcionRepo.deleteInscripcion(inscripcion.getInscripcionId());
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
                // Usa el repositorio separado de socios
                Socio nuevoTitular = socioRepo.findSocioByDni(nuevoTitularDni);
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
                // Usa el repositorio separado de socios
                socioRepo.updateSocio(nuevoTitular);
                
                // Elimina el patrón si lo tiene
                if (socio.isTituloPatron()) {
                    patronRepo.deletePatron(dni);
                }
                
                // Elimina el socio
                // Usa el repositorio separado de socios
                int rows = socioRepo.deleteSocio(dni);
                if (rows > 0) {
                    inscripcionesController.actualizarPrecioInscripcion(inscripcion.getInscripcionId());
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
            // Usa el repositorio separado de socios
            int rows = socioRepo.deleteSocio(dni);
            if (rows > 0) {
                inscripcionesController.actualizarPrecioInscripcion(socio.getInscripcionId());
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

    // ================================================================================
    // ENDPOINTS API
    // ================================================================================

    /**
     * Endpoint API que retorna la lista de todos los socios en formato JSON
     * @return Lista de socios
     */
    @GetMapping(value = "/api/socios", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    // Se ajustó el tipo de retorno para usar ResponseEntity
    public ResponseEntity<List<Socio>> apiListarSocios() {
        // Obtiene todos los socios de la base de datos
        // Usa el repositorio separado de socios
        List<Socio> socios = socioRepo.findAllSocios();
        return ResponseEntity.ok(socios);
    }

    /**
     * Endpoint API que retorna un socio específico en formato JSON
     * @param dni DNI del socio a buscar
     * @return ResponseEntity con el socio o error 404 si no existe
     */
    @GetMapping(value = "/api/socios/{dni}", produces = MediaType.APPLICATION_JSON_VALUE)
    // Se ajustó el tipo de retorno para usar ResponseEntity y se añadió @ResponseBody
    @ResponseBody
    public ResponseEntity<?> apiBuscarSocio(@PathVariable String dni) {
        // Busca el socio por su DNI
        // Usa el repositorio separado de socios
        Socio socio = socioRepo.findSocioByDni(dni);
        // Si no existe, devuelve error 404
        if (socio == null) {
            return ResponseEntity.notFound().build();
        }
        // Si existe, devuelve el socio en formato JSON
        return ResponseEntity.ok(socio);
    }
}
