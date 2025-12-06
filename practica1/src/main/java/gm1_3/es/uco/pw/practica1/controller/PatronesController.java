// ================================================================================
// ARCHIVO: PatronesController.java
// PROPÓSITO: Controlador que gestiona todas las operaciones de patrones
// FUNCIONALIDAD: Listar patrones, dar de alta nuevos patrones, validar edad
// ================================================================================

package gm1_3.es.uco.pw.practica1.controller;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import gm1_3.es.uco.pw.practica1.model.domain.Patron;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;

@Controller
@RequestMapping("/patrones")
public class PatronesController {

    private final PatronRepository patronRepo;

    public PatronesController(PatronRepository patronRepo) {
        this.patronRepo = patronRepo;
    }

    @GetMapping
    public String listarPatrones(Model model) {
        List<Patron> patrones = patronRepo.findAll();
        model.addAttribute("patrones", patrones);
        return "patrones/list";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevoPatron() {
        return "patrones/nueva";
    }

    @PostMapping("/guardar")
    public String guardarPatron(
            @RequestParam String dni,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String fechaNacimiento,
            @RequestParam String fechaExpedicion,
            Model model
    ) {
        try {
            Patron existente = patronRepo.findByDni(dni);
            if (existente != null) {
                model.addAttribute("error", "Ya existe un patrón registrado con el DNI: " + dni);
                return "error";
            }

            LocalDate fn = LocalDate.parse(fechaNacimiento);
            LocalDate fe = LocalDate.parse(fechaExpedicion);

            LocalDate hace18Anos = LocalDate.now().minusYears(18);
            if (fn.isAfter(hace18Anos)) {
                model.addAttribute("error", "El patrón debe ser mayor de 18 años.");
                return "error";
            }

            Patron patron = new Patron(dni, nombre, apellidos, fn, fe, "empleado");
            int rows = patronRepo.addPatron(patron);
            
            if (rows > 0) {
                return "redirect:/patrones";
            } else {
                model.addAttribute("error", "No se pudo insertar el patrón en la base de datos.");
                return "error";
            }
        } catch (DateTimeException dte) {
            model.addAttribute("error", "Formato de fecha inválido. Use yyyy-MM-dd.");
            return "error";
        } catch (Exception ex) {
            model.addAttribute("error", "Error al insertar patrón: " + ex.getMessage());
            return "error";
        }
    }

    @GetMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<Patron>> apiListarPatrones() {
        List<Patron> patrones = patronRepo.findAll();
        return ResponseEntity.ok(patrones);
    }
}
