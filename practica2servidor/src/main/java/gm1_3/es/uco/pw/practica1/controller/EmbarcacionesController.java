// ================================================================================
// ARCHIVO: EmbarcacionesController.java
// PROPÓSITO: Controlador que gestiona todas las operaciones de embarcaciones
// FUNCIONALIDAD: Alta de embarcaciones, asignación de patrones, filtrado por tipo
//                y consultas de embarcaciones disponibles
// ================================================================================

package gm1_3.es.uco.pw.practica1.controller;

// Importaciones para trabajar con listas
import java.util.List;

// Importaciones de Spring Framework para controladores y respuestas HTTP
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

// Importaciones de clases de dominio
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
// Importaciones de repositorios
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionAlquilerReservaRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;

// Anotación que marca esta clase como controlador Spring MVC
@Controller
// Define la ruta base /embarcaciones para todos los métodos
@RequestMapping("/embarcaciones")
public class EmbarcacionesController {

    // Repositorio para acceder a datos de embarcaciones
    private final EmbarcacionAlquilerReservaRepository embarcRepo;
    // Repositorio para acceder a datos de patrones
    private final PatronRepository patronRepo;

    /**
     * Constructor que inyecta las dependencias de los repositorios
     */
    public EmbarcacionesController(EmbarcacionAlquilerReservaRepository embarcRepo, PatronRepository patronRepo) {
        // Asigna el repositorio de embarcaciones
        this.embarcRepo = embarcRepo;
        // Asigna el repositorio de patrones
        this.patronRepo = patronRepo;
    }

    /**
     * Método que lista todas las embarcaciones registradas
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista con la lista de embarcaciones
     */
    @GetMapping
    public String listarEmbarcaciones(Model model) {
        // Obtiene todas las embarcaciones de la base de datos
        List<Embarcacion> embarcaciones = embarcRepo.findAllEmbarcaciones();
        // Añade las embarcaciones al modelo para que la vista pueda acceder a ellas
        model.addAttribute("embarcaciones", embarcaciones);
        // Devuelve la vista que muestra la lista
        return "embarcaciones/list";
    }

    /**
     * Método que muestra el formulario para registrar una nueva embarcación
     * @return nombre de la vista del formulario
     */
    @GetMapping("/nueva")
    public String mostrarFormularioNuevaEmbarcacion() {
        // Devuelve la vista del formulario para dar de alta una embarcación
        return "embarcaciones/nueva";
    }

    /**
     * Método que filtra embarcaciones por tipo
     * @param tipo El tipo de embarcación a filtrar (velero, lancha, etc.)
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista con los resultados del filtro
     */
    @GetMapping("/filtrar-tipo")
    public String filtrarPorTipo(@RequestParam(required = false) String tipo, Model model) {
        // Obtiene todas las embarcaciones
        List<Embarcacion> todas = embarcRepo.findAllEmbarcaciones();
        // Si la lista es null, inicializa una lista vacía
        if (todas == null) todas = List.of(); 

        // Si se proporciona un tipo de filtro
        if (tipo != null && !tipo.isEmpty()) {
            // Filtra las embarcaciones que coinciden con el tipo especificado
            List<Embarcacion> resultados = todas.stream()
                    .filter(e -> tipo.equalsIgnoreCase(e.getTipo()))
                    .toList();
            // Añade los resultados del filtro al modelo
            model.addAttribute("resultados", resultados);
        }
        // Devuelve la vista del filtro
        return "embarcaciones/filtrar-tipo";
    }

    /**
     * Método que muestra el formulario para asignar un patrón a una embarcación
     * @param matricula Matrícula de la embarcación
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista
     */
    @GetMapping("/{matricula}/asignar-patron")
    public String mostrarAsignarPatron(@PathVariable String matricula, Model model) {
        // Busca la embarcación por su matrícula
        Embarcacion emb = embarcRepo.findEmbarcacionByMatricula(matricula);
        // Si no existe la embarcación, muestra una página de error
        if (emb == null) {
            model.addAttribute("error", "Embarcación no encontrada: " + matricula);
            return "error";
        }
        // Añade la embarcación al modelo
        model.addAttribute("embarcacion", emb);
        
        // Obtiene los patrones disponibles (sin embarcación asignada)
        List<Patron> patronesDisponibles = patronRepo.findAvailablePatrones();
        // Añade los patrones al modelo
        model.addAttribute("patrones", patronesDisponibles);
        
        // Devuelve la vista para asignar patrón
        return "embarcaciones/asignar-patron";
    }

    /**
     * Método POST que da de alta una nueva embarcación
     * Asigna automáticamente un patrón empleado si está disponible
     * @param matricula Matrícula única de la embarcación
     * @param nombre Nombre de la embarcación
     * @param tipo Tipo de embarcación (velero, lancha, etc.)
     * @param plazas Número máximo de plazas de la embarcación
     * @param eslora Longitud de la embarcación en metros
     * @param manga Ancho de la embarcación en metros
     * @param calado Profundidad de la embarcación en metros
     * @param model Modelo para pasar datos a la vista
     * @param redirectAttributes Atributos para pasar información en redirecciones
     * @return redirección a la lista de embarcaciones
     */
    @PostMapping("/alta")
    public String darAltaEmbarcacion(
            @RequestParam String matricula,
            @RequestParam String nombre,
            @RequestParam String tipo,
            @RequestParam int plazas,
            @RequestParam float eslora,
            @RequestParam float manga,
            @RequestParam float calado,
            Model model,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        // Verifica si ya existe una embarcación con esa matrícula
        var existente = embarcRepo.findEmbarcacionByMatricula(matricula);
        // Verifica si ya existe una embarcación con ese nombre
        boolean nombreExistente = embarcRepo.findAllEmbarcaciones().stream()
                .anyMatch(e -> e.getNombre().equalsIgnoreCase(nombre));

        // Si la matrícula o el nombre ya existen, muestra un error
        if (existente != null || nombreExistente) {
            redirectAttributes.addFlashAttribute("mensajeError", "❌ Matrícula o nombre ya registrados.");
            return "redirect:/embarcaciones/nueva";
        }

        // Crea un nuevo objeto Embarcacion
        var nueva = new Embarcacion();
        // Asigna la matrícula
        nueva.setMatricula(matricula);
        // Asigna el nombre
        nueva.setNombre(nombre);
        // Asigna el tipo
        nueva.setTipo(tipo);
        // Asigna el número de plazas
        nueva.setPlazas(plazas);
        // Asigna la eslora (longitud)
        nueva.setEslora(eslora);
        // Asigna la manga (ancho)
        nueva.setManga(manga);
        // Asigna el calado (profundidad)
        nueva.setCalado(calado);

        // Busca un patrón disponible (de tipo 'empleado' sin embarcación asignada)
        Patron patronDisponible = patronRepo.findAvailablePatron();
        String mensaje;

        // Si hay un patrón disponible
        if (patronDisponible != null) {
            // Asigna el patrón a la embarcación
            nueva.setPatronId(patronDisponible.getDniPatron());
            // Inserta la embarcación en la base de datos
            int filas = embarcRepo.addEmbarcacion(nueva);
            // Prepara el mensaje según si se insertó correctamente
            mensaje = (filas > 0)
                    ? "✅ Embarcación registrada correctamente. Patrón asignado: "
                        + patronDisponible.getNombre() + " " + patronDisponible.getApellidos()
                    : "❌ Error al registrar en la base de datos.";
        } else {
            // Si no hay patrón disponible, registra la embarcación sin patrón
            nueva.setPatronId(null);
            // Inserta la embarcación en la base de datos
            int filas = embarcRepo.addEmbarcacion(nueva);
            // Prepara el mensaje de registro sin patrón
            mensaje = (filas > 0)
                    ? "✅ Embarcación registrada correctamente. ⚠️ No hay patrón disponible."
                    : "❌ Error al registrar en la base de datos.";
        }

        // Añade el mensaje a los atributos de redirección
        redirectAttributes.addFlashAttribute("mensaje", mensaje);
        // Redirige a la lista de embarcaciones
        return "redirect:/embarcaciones";
    }


    /**
     * Endpoint API que da de alta un nuevo patrón (implementar con repositorio)
     * @param payload Objeto con los datos del patrón
     * @return Respuesta HTTP
     */
    @PostMapping("/api/embarcaciones/patron/alta")
    public ResponseEntity<?> darAltaPatron(@RequestBody Object payload) {
        // Endpoint pendiente de implementación
        return ResponseEntity.ok("Endpoint darAltaPatron (implementar con repositorio)");
    }

    /**
     * Método POST que asocia un patrón a una embarcación existente
     * Verifica que el patrón no esté ya asignado a otra embarcación
     * @param matricula Matrícula de la embarcación
     * @param dniPatron DNI del patrón a asignar
     * @param redirectAttributes Atributos para pasar información en redirecciones
     * @return redirección a la lista de embarcaciones
     */
    @PostMapping("/api/embarcaciones/asociar-patron")
    public String asociarPatron(
            @RequestParam String matricula,
            @RequestParam String dniPatron,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        // Busca la embarcación por su matrícula
        Embarcacion emb = embarcRepo.findEmbarcacionByMatricula(matricula);
        // Si no existe la embarcación, muestra error
        if (emb == null) {
            redirectAttributes.addFlashAttribute("mensajeError", "❌ Embarcación no encontrada: " + matricula);
            return "redirect:/embarcaciones";
        }

        // Busca el patrón por su DNI
        Patron patron = patronRepo.findByDniPatron(dniPatron);
        // Si no existe el patrón, muestra error
        if (patron == null) {
            redirectAttributes.addFlashAttribute("mensajeError", "❌ Patrón no encontrado con DNI: " + dniPatron);
            return "redirect:/embarcaciones";
        }

        // Verifica si este patrón ya está asignado a otra embarcación
        Embarcacion embarcacionActual = embarcRepo.findEmbarcacionByPatron(dniPatron);
        // Si está asignado a otra embarcación diferente, muestra error
        if (embarcacionActual != null && !embarcacionActual.getMatricula().equals(matricula)) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    "❌ Este patrón ya está asignado a otra embarcación: " + embarcacionActual.getMatricula());
            return "redirect:/embarcaciones";
        }

        // Asigna el patrón a la embarcación
        emb.setPatronId(dniPatron);
        // Actualiza la embarcación en la base de datos
        int filas = embarcRepo.updateEmbarcacion(emb);

        // Si la actualización fue exitosa
        if (filas > 0) {
            // Prepara un mensaje de éxito
            String mensaje = "✅ Patrón asignado correctamente: " + patron.getNombre() + " " + patron.getApellidos();
            redirectAttributes.addFlashAttribute("mensaje", mensaje);
        } else {
            // Si hubo error en la actualización
            redirectAttributes.addFlashAttribute("mensajeError", "❌ Error al asignar el patrón.");
        }

        // Redirige a la lista de embarcaciones
        return "redirect:/embarcaciones";
    }


    /**
     * Endpoint API que consulta embarcaciones por tipo (pendiente de implementación)
     * @param tipo Tipo de embarcación a consultar
     * @return Respuesta HTTP
     */
    @GetMapping("/api/embarcaciones/tipo/{tipo}")
    public ResponseEntity<?> consultarEmbarcacionesPorTipo(@PathVariable String tipo) {
        // Endpoint pendiente de implementación
        return ResponseEntity.ok("Endpoint consultarEmbarcacionesPorTipo (implementar con repositorio)");
    }
}
