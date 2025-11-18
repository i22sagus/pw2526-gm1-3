// ================================================================================
// ARCHIVO: AlquileresController.java
// PROPÓSITO: Controlador que gestiona todas las operaciones relacionadas con alquileres
// FUNCIONALIDAD: Maneja búsqueda de embarcaciones disponibles, creación de alquileres,
//                gestión de viajeros, finalización de alquileres y control de disponibilidad
// ================================================================================

package gm1_3.es.uco.pw.practica1.controller;

// Importaciones para manejo de fechas y cálculos de tiempo
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
// Importaciones para uso de colecciones
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Importaciones de Spring Framework para controladores y respuestas HTTP
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

// Importaciones de clases de dominio para trabajar con datos
import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
import gm1_3.es.uco.pw.practica1.model.domain.Patron;
// Importaciones de repositorios para acceso a base de datos
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionAlquilerReservaRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;

// Anotación que marca esta clase como controlador Spring MVC
@Controller
// Define la ruta base /alquileres para todos los métodos de este controlador
@RequestMapping("/alquileres")
public class AlquileresController {

    // Repositorio para acceder a datos de embarcaciones, alquileres y reservas
    private final EmbarcacionAlquilerReservaRepository alquilerRepo;
    // Repositorio para acceder a datos de socios e inscripciones
    private final SocioInscripcionRepository socioRepo;
    // Repositorio para acceder a datos de patrones
    private final PatronRepository patronRepo;

    /**
     * Constructor del controlador que inyecta las dependencias de repositorios
     * mediante inyección de construcción. Esto permite acceder a los datos de la BD.
     */
    public AlquileresController(EmbarcacionAlquilerReservaRepository alquilerRepo, 
                                SocioInscripcionRepository socioRepo,
                                PatronRepository patronRepo) {
        // Asigna el repositorio de alquileres a la variable de instancia
        this.alquilerRepo = alquilerRepo;
        // Asigna el repositorio de socios a la variable de instancia
        this.socioRepo = socioRepo;
        // Asigna el repositorio de patrones a la variable de instancia
        this.patronRepo = patronRepo;
    }

    /**
     * Método que lista todos los alquileres futuros
     * Devuelve solo los alquileres que no han comenzado todavía
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista que muestra la lista de alquileres
     */
    @GetMapping
    public String listarAlquileres(Model model) {
        // Obtiene todos los alquileres de la base de datos
        List<Alquiler> todosAlquileres = alquilerRepo.findAllAlquileres();
        // Obtiene la fecha actual del sistema
        LocalDate hoy = LocalDate.now();
        
        // Filtra solo los alquileres que comienzan hoy o en el futuro
        List<Alquiler> alquileresFuturos = todosAlquileres.stream()
            .filter(alq -> alq.getFechaInicio() != null && !alq.getFechaInicio().isBefore(hoy))
            .toList();
        
        // Añade la lista de alquileres futuros al modelo para que la vista pueda acceder a ellos
        model.addAttribute("alquileres", alquileresFuturos);
        // Devuelve el nombre de la plantilla HTML que mostrará los alquileres
        return "alquileres/list";
    }

    /**
     * Método que muestra el formulario para buscar embarcaciones disponibles
     * @return nombre de la vista del formulario de búsqueda
     */
    @GetMapping("/buscar-disponibles")
    public String mostrarBuscadorDisponibles() {
        // Devuelve la vista del formulario para buscar disponibilidad
        return "alquileres/buscar-disponibles";
    }

    /**
     * Método que busca embarcaciones disponibles en un rango de fechas específico
     * Valida que no haya solapamientos con otros alquileres
     * @param desde fecha de inicio en formato string (yyyy-MM-dd)
     * @param hasta fecha de fin en formato string (yyyy-MM-dd)
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista con los resultados
     */
    @GetMapping("/buscar-disponibles-resultados")
    public String buscarDisponibles(
            @RequestParam String desde,
            @RequestParam String hasta,
            Model model
    ) {
        try {
            // Convierte las fechas del formato string a objetos LocalDate
            LocalDate fechaInicio = LocalDate.parse(desde);
            LocalDate fechaFin = LocalDate.parse(hasta);

            // Valida que la fecha de fin sea posterior a la de inicio
            if (fechaFin.isBefore(fechaInicio)) {
                // Si no es válido, añade un mensaje de error al modelo
                model.addAttribute("error", "La fecha de fin debe ser posterior a la fecha de inicio");
                // Devuelve la vista del formulario para que el usuario corrija
                return "alquileres/buscar-disponibles";
            }

            // Obtiene todas las embarcaciones disponibles del sistema
            List<Embarcacion> todasEmbarcaciones = alquilerRepo.findAllEmbarcaciones();
            // Obtiene todos los alquileres existentes
            List<Alquiler> todosAlquileres = alquilerRepo.findAllAlquileres();
            
            // Filtra las embarcaciones que no están alquiladas en el rango de fechas seleccionado
            List<Embarcacion> disponibles = todasEmbarcaciones.stream()
                .filter(emb -> {
                    // Para cada embarcación, verifica si hay solapamiento con alquileres existentes
                    boolean estaAlquilada = todosAlquileres.stream()
                        .anyMatch(alq -> alq.getMatricula().equals(emb.getMatricula()) &&
                            !(fechaFin.isBefore(alq.getFechaInicio()) || fechaInicio.isAfter(alq.getFechaFin())));
                    // Devuelve true si la embarcación NO está alquilada en esas fechas
                    return !estaAlquilada;
                })
                .toList();
            
            // Añade las embarcaciones disponibles al modelo
            model.addAttribute("disponibles", disponibles);
            // Devuelve las fechas seleccionadas para que aparezcan en el formulario
            model.addAttribute("desde", desde);
            model.addAttribute("hasta", hasta);
        } catch (Exception e) {
            // Si ocurre algún error en la búsqueda, añade un mensaje de error
            model.addAttribute("error", "Error al buscar embarcaciones: " + e.getMessage());
        }
        // Devuelve la vista con los resultados
        return "alquileres/buscar-disponibles";
    }

    /**
     * Método que muestra el formulario para crear un nuevo alquiler
     * Obtiene los socios con título de patrón y todas las embarcaciones disponibles
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista del formulario
     */
    @GetMapping("/nueva-reserva")
    public String mostrarFormularioNuevaReserva(Model model) {
        // Obtiene todos los socios y filtra solo aquellos que tienen título de patrón
        List<Socio> sociosPatrones = socioRepo.findAllSocios().stream()
            .filter(Socio::isTituloPatron)
            .toList();
        
        // Obtiene todas las embarcaciones disponibles en el sistema
        List<Embarcacion> embarcaciones = alquilerRepo.findAllEmbarcaciones();
        
        // Añade los socios patrones al modelo para que se muestren en el formulario
        model.addAttribute("sociosPatrones", sociosPatrones);
        // Añade las embarcaciones al modelo
        model.addAttribute("embarcaciones", embarcaciones);
        
        // Devuelve la vista con el formulario para crear un nuevo alquiler
        return "alquileres/nueva-reserva";
    }

    /**
     * Método POST que procesa la creación de un nuevo alquiler
     * Valida el socio, embarcación, fechas y reglas de temporada
     * @param dniSocio DNI del socio que va a alquilar
     * @param matricula Matrícula de la embarcación a alquilar
     * @param fechaInicio Fecha de inicio del alquiler
     * @param fechaFin Fecha de fin del alquiler
     * @param numPlazas Número de plazas que se van a ocupar
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de alquileres o vuelta al formulario con error
     */
    @PostMapping("/alquilar")
    public String alquilarEmbarcacion(
            @RequestParam String dniSocio,
            @RequestParam String matricula,
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin,
            @RequestParam int numPlazas,
            Model model
    ) {
        try {
            // Busca el socio por su DNI en la base de datos
            Socio socio = socioRepo.findSocioByDni(dniSocio);
            // Si no existe el socio, muestra un error
            if (socio == null) {
                model.addAttribute("error", "No se encontró el socio con DNI: " + dniSocio);
                return mostrarFormularioNuevaReserva(model);
            }
            
            // Valida que el socio tenga título de patrón para poder alquilar
            if (!socio.isTituloPatron()) {
                model.addAttribute("error", "El socio debe tener título de patrón para alquilar una embarcación");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // Busca la embarcación por su matrícula
            Embarcacion embarcacion = alquilerRepo.findEmbarcacionByMatricula(matricula);
            // Si no existe la embarcación, muestra un error
            if (embarcacion == null) {
                model.addAttribute("error", "No se encontró la embarcación con matrícula: " + matricula);
                return mostrarFormularioNuevaReserva(model);
            }
            
            // Convierte las fechas de string a objetos LocalDate
            LocalDate inicio = LocalDate.parse(fechaInicio);
            LocalDate fin = LocalDate.parse(fechaFin);
            
            // Valida que la fecha de fin sea posterior a la de inicio
            if (fin.isBefore(inicio)) {
                model.addAttribute("error", "La fecha de fin debe ser posterior a la fecha de inicio");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // Valida que la fecha de inicio no sea anterior a hoy
            if (inicio.isBefore(LocalDate.now())) {
                model.addAttribute("error", "La fecha de inicio no puede ser anterior a hoy");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // Calcula el número de días que durará el alquiler (incluyendo ambas fechas)
            long dias = ChronoUnit.DAYS.between(inicio, fin) + 1;
            // Obtiene el mes de la fecha de inicio
            int mesInicio = inicio.getMonthValue();
            
            // Determina si es temporada baja (octubre a abril)
            boolean esTemporadaBaja = (mesInicio >= 10 || mesInicio <= 4);
            
            // Valida las reglas de alquiler según la temporada
            if (esTemporadaBaja) {
                // En temporada baja solo se puede alquilar máximo 3 días
                if (dias > 3) {
                    model.addAttribute("error", "En temporada baja (octubre-abril) solo se puede alquilar por máximo 3 días. Días solicitados: " + dias);
                    return mostrarFormularioNuevaReserva(model);
                }
            } else {
                // En temporada alta solo se puede alquilar 7 o 14 días
                if (dias != 7 && dias != 14) {
                    model.addAttribute("error", "En temporada alta (mayo-septiembre) solo se puede alquilar por 1 semana (7 días) o 2 semanas (14 días). Días solicitados: " + dias);
                    return mostrarFormularioNuevaReserva(model);
                }
            }
            
            // Obtiene todos los alquileres existentes para validar disponibilidad
            List<Alquiler> alquileresExistentes = alquilerRepo.findAllAlquileres();
            // Verifica si la embarcación está disponible en el rango de fechas solicitado
            boolean estaDisponible = alquileresExistentes.stream()
                .noneMatch(alq -> alq.getMatricula().equals(matricula) &&
                    !(fin.isBefore(alq.getFechaInicio()) || inicio.isAfter(alq.getFechaFin())));
            
            // Si la embarcación no está disponible, muestra un error
            if (!estaDisponible) {
                model.addAttribute("error", "La embarcación no está disponible en las fechas seleccionadas");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // Valida que el número de plazas sea válido (entre 1 y la capacidad de la embarcación)
            if (numPlazas < 1 || numPlazas > embarcacion.getPlazas()) {
                model.addAttribute("error", "El número de plazas debe estar entre 1 y " + embarcacion.getPlazas() + " (capacidad de la embarcación)");
                return mostrarFormularioNuevaReserva(model);
            }
            
            // Calcula el precio total: 20 euros por plaza y día
            float precioTotal = numPlazas * dias * 20.0f;
            
            // Genera un nuevo ID para el alquiler (incrementando el máximo existente)
            int nuevoId = alquileresExistentes.stream()
                .mapToInt(Alquiler::getAlquilerId)
                .max()
                .orElse(0) + 1;
            
            // Guarda el ID del patrón original de la embarcación
            String patronOriginalId = embarcacion.getPatronId();
            
            // Si el socio no existe como patrón en la tabla PATRON, lo crea
            if (!patronRepo.existsPatronByDni(dniSocio)) {
                patronRepo.createPatronSocio(socio);
            }
            
            // Asigna el socio como patrón temporal de la embarcación durante el alquiler
            alquilerRepo.updatePatronEmbarcacion(matricula, dniSocio);
            
            // Crea el nuevo objeto Alquiler con los datos ingresados
            Alquiler nuevoAlquiler = new Alquiler(
                nuevoId,
                socio.getInscripcionId(),
                matricula,
                inicio,
                fin,
                numPlazas,
                precioTotal,
                patronOriginalId
            );
            
            // Inserta el nuevo alquiler en la base de datos
            alquilerRepo.addAlquiler(nuevoAlquiler);
            
            // Añade un mensaje de éxito al modelo
            model.addAttribute("success", "Alquiler realizado con éxito. Precio total: €" + precioTotal + ". Usted es ahora el patrón de la embarcación durante el alquiler.");
            // Redirige a la lista de alquileres
            return "redirect:/alquileres";
            
        } catch (Exception e) {
            // Si ocurre algún error, muestra un mensaje de error
            model.addAttribute("error", "Error al procesar el alquiler: " + e.getMessage());
            return mostrarFormularioNuevaReserva(model);
        }
    }

    /**
     * Método que muestra el formulario para añadir un viajero a un alquiler existente
     * @param alquilerId ID del alquiler
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista del formulario
     */
    @GetMapping("/anadir-viajero")
    public String mostrarFormularioAnadirViajero(@RequestParam int alquilerId, Model model) {
        try {
            // Busca el alquiler por su ID
            Alquiler alquiler = alquilerRepo.findAlquilerById(alquilerId);
            // Si no existe el alquiler, muestra un error
            if (alquiler == null) {
                model.addAttribute("error", "No se encontró el alquiler con ID: " + alquilerId);
                return "redirect:/alquileres";
            }

            // Obtiene todos los socios disponibles en el sistema
            List<Socio> todosSocios = socioRepo.findAllSocios();
            
            // Obtiene los DNIs de los socios que ya viajan en este alquiler
            List<String> dnisViajeros = alquilerRepo.findDnisViajerosEnAlquiler(alquilerId);
            
            // Filtra solo los socios que no están ya viajando en este alquiler
            List<Socio> sociosDisponibles = todosSocios.stream()
                .filter(socio -> !dnisViajeros.contains(socio.getDni()))
                .toList();

            // Cuenta cuántos viajeros ya hay en el alquiler
            int viajerosActuales = alquilerRepo.countViajerosEnAlquiler(alquilerId);
            // Calcula cuántas plazas libres quedan
            int plazasDisponibles = alquiler.getPlazas() - viajerosActuales;

            // Añade el alquiler al modelo
            model.addAttribute("alquiler", alquiler);
            // Añade los socios disponibles para elegir
            model.addAttribute("sociosDisponibles", sociosDisponibles);
            // Añade el número de viajeros actuales
            model.addAttribute("viajerosActuales", viajerosActuales);
            // Añade el número de plazas disponibles
            model.addAttribute("plazasDisponibles", plazasDisponibles);
            
            // Devuelve la vista con el formulario
            return "alquileres/anadir-viajero";
        } catch (Exception e) {
            // Si ocurre algún error, muestra un mensaje
            model.addAttribute("error", "Error al cargar el formulario: " + e.getMessage());
            return "redirect:/alquileres";
        }
    }

    /**
     * Método POST que añade un viajero a un alquiler existente
     * @param alquilerId ID del alquiler
     * @param dniSocio DNI del socio a añadir como viajero
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de viajeros del alquiler
     */
    @PostMapping("/anadir-viajero")
    public String anadirViajero(
            @RequestParam int alquilerId,
            @RequestParam String dniSocio,
            Model model
    ) {
        try {
            // Busca el alquiler por su ID
            Alquiler alquiler = alquilerRepo.findAlquilerById(alquilerId);
            // Si no existe, muestra error
            if (alquiler == null) {
                model.addAttribute("error", "No se encontró el alquiler con ID: " + alquilerId);
                return "redirect:/alquileres";
            }

            // Busca el socio por su DNI
            Socio socio = socioRepo.findSocioByDni(dniSocio);
            // Si no existe el socio, muestra error
            if (socio == null) {
                model.addAttribute("error", "No se encontró el socio con DNI: " + dniSocio);
                return mostrarFormularioAnadirViajero(alquilerId, model);
            }

            // Verifica si el socio ya está registrado como viajero en este alquiler
            if (alquilerRepo.existeViajero(dniSocio, alquilerId)) {
                model.addAttribute("error", "Este socio ya está registrado como viajero en este alquiler");
                return mostrarFormularioAnadirViajero(alquilerId, model);
            }

            // Cuenta cuántos viajeros hay actualmente en el alquiler
            int viajerosActuales = alquilerRepo.countViajerosEnAlquiler(alquilerId);
            // Si ya hay tantos viajeros como plazas, no se puede añadir más
            if (viajerosActuales >= alquiler.getPlazas()) {
                model.addAttribute("error", "No hay plazas disponibles en este alquiler");
                return mostrarFormularioAnadirViajero(alquilerId, model);
            }

            // Añade el viajero a la tabla VIAJAN
            alquilerRepo.addViajero(dniSocio, alquilerId);
            
            // Añade un mensaje de éxito
            model.addAttribute("success", "Viajero añadido correctamente");
            // Redirige a la lista de viajeros del alquiler
            return "redirect:/alquileres/mostrar-viajeros?alquilerId=" + alquilerId;
            
        } catch (Exception e) {
            // Si ocurre algún error, muestra un mensaje
            model.addAttribute("error", "Error al añadir viajero: " + e.getMessage());
            return mostrarFormularioAnadirViajero(alquilerId, model);
        }
    }

    /**
     * Método que muestra la lista de viajeros de un alquiler específico
     * @param alquilerId ID del alquiler
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista
     */
    @GetMapping("/mostrar-viajeros")
    public String mostrarViajeros(@RequestParam int alquilerId, Model model) {
        try {
            // Busca el alquiler por su ID
            Alquiler alquiler = alquilerRepo.findAlquilerById(alquilerId);
            // Si no existe, muestra error
            if (alquiler == null) {
                model.addAttribute("error", "No se encontró el alquiler con ID: " + alquilerId);
                return "redirect:/alquileres";
            }

            // Busca la embarcación por su matrícula
            Embarcacion embarcacion = alquilerRepo.findEmbarcacionByMatricula(alquiler.getMatricula());
            // Busca el patrón de la embarcación si existe
            Patron patron = null;
            if (embarcacion != null && embarcacion.getPatronId() != null) {
                patron = patronRepo.findByDni(embarcacion.getPatronId());
            }

            // Obtiene los DNIs de todos los viajeros del alquiler
            List<String> dnisViajeros = alquilerRepo.findDnisViajerosEnAlquiler(alquilerId);
            
            // Convierte los DNIs en objetos Socio completos
            List<Socio> viajeros = dnisViajeros.stream()
                .map(dni -> socioRepo.findSocioByDni(dni))
                .filter(socio -> socio != null)
                .toList();

            // Añade el alquiler al modelo
            model.addAttribute("alquiler", alquiler);
            // Añade la embarcación al modelo
            model.addAttribute("embarcacion", embarcacion);
            // Añade el patrón al modelo
            model.addAttribute("patron", patron);
            // Añade los viajeros al modelo
            model.addAttribute("viajeros", viajeros);
            
            // Devuelve la vista con los viajeros
            return "alquileres/mostrar-viajeros";
        } catch (Exception e) {
            // Si ocurre algún error, muestra un mensaje
            model.addAttribute("error", "Error al cargar los viajeros: " + e.getMessage());
            return "redirect:/alquileres";
        }
    }

    /**
     * Método POST que elimina un viajero de un alquiler
     * @param alquilerId ID del alquiler
     * @param dniSocio DNI del socio a eliminar
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de viajeros
     */
    @PostMapping("/eliminar-viajero")
    public String eliminarViajero(
            @RequestParam int alquilerId,
            @RequestParam String dniSocio,
            Model model
    ) {
        try {
            // Elimina el registro de viajero de la tabla VIAJAN
            alquilerRepo.removeViajero(dniSocio, alquilerId);
            // Redirige a la lista de viajeros del alquiler
            return "redirect:/alquileres/mostrar-viajeros?alquilerId=" + alquilerId;
        } catch (Exception e) {
            // Si ocurre algún error, muestra un mensaje
            model.addAttribute("error", "Error al eliminar viajero: " + e.getMessage());
            return "redirect:/alquileres/mostrar-viajeros?alquilerId=" + alquilerId;
        }
    }

    /**
     * Método POST que finaliza un alquiler existente
     * Restaura el patrón original de la embarcación y elimina el alquiler
     * @param alquilerId ID del alquiler a finalizar
     * @param model Modelo para pasar datos a la vista
     * @return redirección a la lista de alquileres
     */
    @PostMapping("/finalizar-alquiler")
    public String finalizarAlquiler(@RequestParam int alquilerId, Model model) {
        try {
            // Busca el alquiler por su ID
            Alquiler alquiler = alquilerRepo.findAlquilerById(alquilerId);
            // Si no existe, muestra error
            if (alquiler == null) {
                model.addAttribute("error", "No se encontró el alquiler con ID: " + alquilerId);
                return "redirect:/alquileres";
            }

            // Valida que exista el patrón original registrado
            if (alquiler.getPatronOriginalId() == null) {
                model.addAttribute("error", "El alquiler no tiene patrón original registrado");
                return "redirect:/alquileres";
            }

            // Obtiene todos los DNIs de los viajeros del alquiler
            List<String> dnisViajeros = alquilerRepo.findDnisViajerosEnAlquiler(alquilerId);
            // Elimina todos los viajeros registrados en este alquiler
            for (String dni : dnisViajeros) {
                alquilerRepo.removeViajero(dni, alquilerId);
            }

            // Restaura el patrón original de la embarcación
            alquilerRepo.updatePatronEmbarcacion(alquiler.getMatricula(), alquiler.getPatronOriginalId());

            // Elimina el alquiler de la base de datos
            alquilerRepo.deleteAlquiler(alquilerId);

            // Añade un mensaje de éxito
            model.addAttribute("success", "Alquiler finalizado correctamente. El patrón empleado ha sido restaurado y el alquiler ha sido eliminado.");
            // Redirige a la lista de alquileres
            return "redirect:/alquileres";
            
        } catch (Exception e) {
            // Si ocurre algún error, muestra un mensaje
            model.addAttribute("error", "Error al finalizar alquiler: " + e.getMessage());
            return "redirect:/alquileres";
        }
    }
}
