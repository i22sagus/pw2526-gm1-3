// ================================================================================
// ARCHIVO: InscripcionesController.java
// PROPÓSITO: Controlador que gestiona todas las operaciones de inscripciones
// FUNCIONALIDAD: Lista inscripciones, crea nuevas, amplía, convierte tipos,
//                gestiona socios dentro de inscripciones y calcula cuotas
// ================================================================================

package gm1_3.es.uco.pw.practica1.controller;

// Importaciones para manejo de fechas
import java.time.DateTimeException;
import java.time.LocalDate;
// Importaciones para trabajar con colecciones
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

// Importaciones de Spring Framework
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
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
import gm1_3.es.uco.pw.practica1.model.repository.InscripcionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioRepository;

// Anotación que marca esta clase como controlador Spring MVC
@Controller
public class InscripcionesController {

    // Repositorios para acceder a datos (inyección de dependencia)
    @Autowired
    private InscripcionRepository inscripcionRepo;
    
    @Autowired
    private SocioRepository socioRepo;
    
    @Autowired
    private PatronRepository patronRepo;

    // ================================================================================
    // LISTADO Y DETALLES DE INSCRIPCIONES
    // ================================================================================

    /**
     * Método que lista todas las inscripciones junto con sus socios asociados
     */
    @GetMapping("/inscripciones")
    public String listarInscripciones(Model model) {
        try {
            List<Inscripcion> inscripciones = inscripcionRepo.findAllInscripciones();
            List<Map<String, Object>> inscripcionesConSocios = new ArrayList<>();
            
            for (Inscripcion inscripcion : inscripciones) {
                Map<String, Object> inscripcionData = new HashMap<>();
                inscripcionData.put("inscripcion", inscripcion);
                
                List<Socio> socios = socioRepo.findSociosByInscripcion(inscripcion.getInscripcionId());
                inscripcionData.put("socios", socios);
                
                Socio titular = socios.stream()
                    .filter(Socio::isEsTitular)
                    .findFirst()
                    .orElse(null);
                inscripcionData.put("titular", titular);
                
                long numFamiliares = socios.stream()
                    .filter(s -> !s.isEsTitular())
                    .count();
                inscripcionData.put("numFamiliares", numFamiliares);
                
                inscripcionesConSocios.add(inscripcionData);
            }
            
            model.addAttribute("inscripcionesConSocios", inscripcionesConSocios);
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar las inscripciones: " + e.getMessage());
        }
        
        return "inscripciones/list";
    }

    /**
     * Método que muestra los detalles de una inscripción específica
     */
    @GetMapping("/inscripciones/{id}")
    public String verDetalleInscripcion(@PathVariable int id, Model model) {
        try {
            Inscripcion inscripcion = inscripcionRepo.findInscripcionById(id);
            
            if (inscripcion == null) {
                model.addAttribute("error", "No se encontró la inscripción con ID: " + id);
                return "inscripciones/list";
            }
            
            List<Socio> socios = socioRepo.findSociosByInscripcion(id);
            
            Socio titular = socios.stream()
                .filter(Socio::isEsTitular)
                .findFirst()
                .orElse(null);
            
            List<Socio> familiares = socios.stream()
                .filter(s -> !s.isEsTitular())
                .toList();
            
            model.addAttribute("inscripcion", inscripcion);
            model.addAttribute("titular", titular);
            model.addAttribute("familiares", familiares);
            model.addAttribute("totalSocios", socios.size());
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los detalles: " + e.getMessage());
        }
        
        return "inscripciones/detalle";
    }

    // ================================================================================
    // CREACIÓN DE INSCRIPCIONES Y ALTA DE SOCIOS
    // ================================================================================

    /**
     * Método que muestra el formulario para seleccionar el tipo de inscripción
     */
    @GetMapping("/socios/inscribir")
    public String mostrarSeleccionTipoInscripcion() {
        return "socios/seleccionar-tipo-inscripcion";
    }

    /**
     * Método que muestra el formulario para crear una nueva inscripción
     */
    @GetMapping("/socios/inscribir/nueva-inscripcion")
    public String mostrarFormularioNuevaInscripcion() {
        return "socios/nueva-inscripcion-form";
    }

    /**
     * Método POST que crea una nueva inscripción y muestra el formulario para el socio
     */
    @PostMapping("/socios/inscribir/nueva-inscripcion")
    public String crearInscripcionYMostrarFormularioSocio(
            @RequestParam String tipo,
            @RequestParam Float cuota,
            Model model
    ) {
        try {
            if (!tipo.equals("individual") && !tipo.equals("familiar")) {
                model.addAttribute("error", "Tipo de inscripción inválido.");
                return "error";
            }

            List<Inscripcion> inscripciones = inscripcionRepo.findAllInscripciones();
            int nuevoId = 1;
            
            if (!inscripciones.isEmpty()) {
                Set<Integer> idsExistentes = inscripciones.stream()
                    .map(Inscripcion::getInscripcionId)
                    .collect(Collectors.toCollection(TreeSet::new));
                
                for (int i = 1; i <= idsExistentes.size() + 1; i++) {
                    if (!idsExistentes.contains(i)) {
                        nuevoId = i;
                        break;
                    }
                }
            }

            LocalDate fechaCreacion = LocalDate.now();
            Inscripcion nuevaInscripcion = new Inscripcion(nuevoId, tipo, cuota, fechaCreacion);
            
            int rows = inscripcionRepo.addInscripcion(nuevaInscripcion);
            if (rows > 0) {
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
     * Método que muestra las inscripciones existentes para seleccionar una
     */
    @GetMapping("/socios/inscribir/seleccionar-inscripcion")
    public String mostrarSeleccionInscripcionExistente(Model model) {
        List<Inscripcion> inscripciones = inscripcionRepo.findAllInscripciones();
        model.addAttribute("inscripciones", inscripciones);
        model.addAttribute("socioRepo", socioRepo);
        return "socios/seleccionar-inscripcion-existente";
    }

    /**
     * Método que muestra el formulario para ingresar datos de un nuevo socio
     */
    @GetMapping("/socios/inscribir/con-inscripcion")
    public String mostrarFormularioDatosSocio(
            @RequestParam Integer inscripcionId,
            Model model
    ) {
        Inscripcion inscripcion = inscripcionRepo.findInscripcionById(inscripcionId);
        if (inscripcion == null) {
            model.addAttribute("error", "Inscripción no encontrada: " + inscripcionId);
            return "error";
        }
        
        if ("individual".equals(inscripcion.getTipo())) {
            int numSocios = socioRepo.countSociosByInscripcion(inscripcionId);
            if (numSocios >= 1) {
                model.addAttribute("error", "Las inscripciones individuales no pueden tener más de 1 socio. Por favor, convierta la inscripción a familiar primero.");
                return "error";
            }
        }
        
        List<Socio> sociosExistentes = socioRepo.findSociosByInscripcion(inscripcionId);
        boolean tieneTitular = sociosExistentes.stream().anyMatch(Socio::isEsTitular);
        
        model.addAttribute("inscripcionId", inscripcionId);
        model.addAttribute("tieneTitular", tieneTitular);
        model.addAttribute("numSociosExistentes", sociosExistentes.size());
        
        return "socios/datos-socio-form";
    }

    /**
     * Método POST que guarda un nuevo socio en la base de datos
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

            Socio existente = socioRepo.findSocioByDni(dni);
            if (existente != null) {
                model.addAttribute("error", "Ya existe un socio registrado con el DNI: " + dni);
                return "error";
            }

            Inscripcion inscripcion = inscripcionRepo.findInscripcionById(inscripcionId);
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
            
            List<Socio> sociosExistentes = socioRepo.findSociosByInscripcion(inscripcionId);
            boolean tieneTitular = sociosExistentes.stream().anyMatch(Socio::isEsTitular);
            
            if (esMenor) {
                if (!tieneTitular) {
                    model.addAttribute("error", "Los menores de edad solo pueden añadirse a inscripciones existentes con un titular adulto.");
                    return "error";
                }
                esTitular = false;
                tituloPatron = false;
            } else {
                if (fn.isAfter(hace18Anos)) {
                    model.addAttribute("error", "El socio debe ser mayor de 18 años para ser titular.");
                    return "error";
                }
            }

            Socio socio = new Socio(dni, nombre, apellidos, fn, direccion, fechaAlta, tituloPatron, esTitular, inscripcionId);
            int rows = socioRepo.addSocio(socio);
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

    // ================================================================================
    // AMPLIAR Y CONVERTIR INSCRIPCIONES
    // ================================================================================

    /**
     * Método que muestra el formulario para ampliar una inscripción (añadir miembros)
     */
    @GetMapping("/inscripciones/{id}/ampliar")
    public String mostrarAmpliarInscripcion(@PathVariable int id, Model model) {
        model.addAttribute("inscripcionId", id);
        return "inscripciones/ampliar";
    }

    /**
     * Método POST que añade un nuevo miembro a una inscripción familiar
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

            Socio existente = socioRepo.findSocioByDni(dni);
            if (existente != null) {
                model.addAttribute("error", "Ya existe un socio registrado con el DNI: " + dni);
                return "error";
            }

            Inscripcion ins = inscripcionRepo.findInscripcionById(inscripcionId);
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
                esTitular = false;
                tituloPatron = false;
            }
            
            Socio nuevo = new Socio(dni, nombre, apellidos, fn, direccion, LocalDate.now(), tituloPatron, esTitular, inscripcionId);
            int rows = socioRepo.addSocio(nuevo);
            if (rows > 0) {
                if (tituloPatron) {
                    Patron patron = new Patron(dni, nombre, apellidos, fn, LocalDate.now(), "socio");
                    patronRepo.addPatron(patron);
                }
                
                actualizarPrecioInscripcion(inscripcionId);
                
                return "redirect:/socios";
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
     * Método POST que convierte una inscripción individual a familiar
     */
    @PostMapping("/inscripciones/{id}/convertir-familiar")
    public String convertirAFamiliar(@PathVariable int id, Model model) {
        try {
            Inscripcion inscripcion = inscripcionRepo.findInscripcionById(id);
            if (inscripcion == null) {
                model.addAttribute("error", "Inscripción no encontrada: " + id);
                return "error";
            }
            
            if (!"individual".equals(inscripcion.getTipo())) {
                model.addAttribute("error", "La inscripción ya es de tipo familiar.");
                return "error";
            }
            
            inscripcion.setTipo("familiar");
            int rows = inscripcionRepo.updateInscripcion(inscripcion);
            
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

    // ================================================================================
    // ENDPOINTS API
    // ================================================================================

    /**
     * Endpoint API que retorna la lista de todas las inscripciones en formato JSON
     */
    @GetMapping(value = "/api/inscripciones", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Inscripcion> apiListarInscripciones() {
        return inscripcionRepo.findAllInscripciones();
    }

    // ================================================================================
    // MÉTODOS PRIVADOS DE UTILIDAD
    // ================================================================================

    /**
     * Método público que actualiza automáticamente el precio de una inscripción
     * Puede ser llamado desde otros controladores
     */
    public void actualizarPrecioInscripcion(int inscripcionId) {
        try {
            Inscripcion inscripcion = inscripcionRepo.findInscripcionById(inscripcionId);
            if (inscripcion == null) {
                return;
            }
            
            List<Socio> socios = socioRepo.findSociosByInscripcion(inscripcionId);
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
            
            if (numAdultos > 0) {
                precioTotal += 300;
                if (numAdultos > 1) {
                    precioTotal += (numAdultos - 1) * 250;
                }
            }
            
            precioTotal += numMenores * 100;
            
            inscripcion.setCuota(precioTotal);
            inscripcionRepo.updateInscripcion(inscripcion);
            
        } catch (Exception e) {
            System.err.println("Error al actualizar precio de inscripción: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método privado que valida el formato del DNI
     */
    private boolean validarFormatoDNI(String dni) {
        if (dni == null || dni.isBlank()) {
            return false;
        }
        
        dni = dni.trim().toUpperCase();
        
        return dni.matches("^\\d{8}[A-Z]$");
    }
}
