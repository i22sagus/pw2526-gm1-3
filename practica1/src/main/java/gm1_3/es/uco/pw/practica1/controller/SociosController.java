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
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;

/**
 * Controlador para la gestión de socios e inscripciones del club náutico.
 * Maneja vistas HTML y endpoints API para operaciones CRUD de socios.
 */
@Controller
public class SociosController {

    private final SocioInscripcionRepository repo;

    public SociosController(SocioInscripcionRepository repo) {
        this.repo = repo;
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
     * Listar todas las inscripciones.
     * @param model Modelo para pasar datos a la vista
     * @return Vista con listado de inscripciones
     */
    @GetMapping("/inscripciones")
    public String listarInscripciones(Model model) {
        List<Inscripcion> inscripciones = repo.findAllInscripciones();
        model.addAttribute("inscripciones", inscripciones);
        return "inscripciones/list";
    }

    /**
     * Mostrar formulario para inscribir un nuevo socio.
     * @return Vista del formulario de inscripción
     */
    @GetMapping("/socios/inscribir")
    public String mostrarFormularioInscripcion() {
        return "socios/inscribir";
    }

    /**
     * Procesar inscripción de nuevo socio.
     * Mejorado con validaciones de existencia de DNI
     */
    @PostMapping("/socios/inscribir")
    public String inscribirSocio(
            @RequestParam String dni,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String fechaNacimiento,
            @RequestParam String direccion,
            @RequestParam(defaultValue = "false") boolean tituloPatron,
            @RequestParam(defaultValue = "true") boolean esTitular,
            @RequestParam int inscripcionId,
            Model model
    ) {
        try {
            // Validar que el socio no exista ya
            Socio existente = repo.findSocioByDni(dni);
            if (existente != null) {
                model.addAttribute("error", "Ya existe un socio registrado con el DNI: " + dni);
                return "error";
            }

            // Validar existencia de inscripción
            Inscripcion ins = repo.findInscripcionById(inscripcionId);
            if (ins == null) {
                model.addAttribute("error", "Inscripción con id " + inscripcionId + " no encontrada.");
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
}
