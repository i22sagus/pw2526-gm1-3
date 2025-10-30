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

@Controller
public class SociosController {

    private final SocioInscripcionRepository repo;

    public SociosController(SocioInscripcionRepository repo) {
        this.repo = repo;
    }

    // -----------------------
    // VISTAS (HTML / Thymeleaf)
    // -----------------------

    @GetMapping("/socios")
    public String listarSocios(Model model) {
        List<Socio> socios = repo.findAllSocios();
        model.addAttribute("socios", socios);
        return "socios/list"; // plantilla: templates/socios/list.html
    }

    @GetMapping("/inscripciones")
    public String listarInscripciones(Model model) {
        List<Inscripcion> inscripciones = repo.findAllInscripciones();
        model.addAttribute("inscripciones", inscripciones);
        return "inscripciones/list"; // plantilla: templates/inscripciones/list.html
    }

    /**
     * inscribirSocio()
     * Recibe datos de formulario, valida mínimamente y añade socio.
     * Si la inscripcion indicada no existe devuelve error de vista.
     */
    @PostMapping("/socios/inscribir")
    public String inscribirSocio(
            @RequestParam String dni,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String fechaNacimiento, // formato ISO: yyyy-MM-dd
            @RequestParam String direccion,
            @RequestParam(defaultValue = "true") boolean esTitular,
            @RequestParam(defaultValue = "false") boolean tituloPatron,
            @RequestParam int inscripcionId,
            Model model
    ) {
        try {
            // validar existencia de inscripcion
            Inscripcion ins = repo.findInscripcionById(inscripcionId);
            if (ins == null) {
                model.addAttribute("error", "Inscripción con id " + inscripcionId + " no encontrada.");
                return "error";
            }

            LocalDate fn = LocalDate.parse(fechaNacimiento);
            LocalDate fechaAlta = LocalDate.now();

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
     * ampliarInscripcion()
     * Añade un nuevo socio a una inscripción existente (ej. añadir hijo/adulto a inscripción familiar).
     * Route: POST /inscripciones/{id}/ampliar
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
            Inscripcion ins = repo.findInscripcionById(inscripcionId);
            if (ins == null) {
                model.addAttribute("error", "Inscripción no encontrada: " + inscripcionId);
                return "error";
            }
            LocalDate fn = LocalDate.parse(fechaNacimiento);
            Socio nuevo = new Socio(dni, nombre, apellidos, fn, direccion, LocalDate.now(), tituloPatron, esTitular, inscripcionId);
            int rows = repo.addSocio(nuevo);
            if (rows > 0) {
                // aquí podrías actualizar la cuota/estado de la inscripcion si tu lógica lo exige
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
     * incorporarTituloPatron()
     * Actualiza el campo tituloPatron del socio.
     * Route: POST /socios/{dni}/titulo
     */
    @PostMapping("/socios/{dni}/titulo")
    public String incorporarTituloPatron(@PathVariable String dni,
                                         @RequestParam(defaultValue = "true") boolean tieneTitulo,
                                         Model model) {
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

    // -----------------------
    // ENDPOINTS JSON (API simple)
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

    // Ejemplo: buscar socio por dni vía API
    @GetMapping(value = "/api/socios/{dni}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> apiGetSocio(@PathVariable String dni) {
        Socio s = repo.findSocioByDni(dni);
        if (s == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(s);
    }
    
    // -----------------------
    // Buscar socio por DNI (vista HTML)
    // -----------------------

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

}