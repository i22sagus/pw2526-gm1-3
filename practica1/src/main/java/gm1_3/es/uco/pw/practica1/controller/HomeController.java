package gm1_3.es.uco.pw.practica1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;

@Controller
public class HomeController {

    private final SocioInscripcionRepository repo;

    public HomeController(SocioInscripcionRepository repo) {
        this.repo = repo;
        // si tienes un fichero de SQLs como en el ejemplo, podrías configurar aquí:
        // this.repo.setSQLQueriesFileName("./src/main/resources/db/sql.properties");
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("message", "Bienvenido - HomeController");
        // opcional: mostrar conteos básicos
        try {
            model.addAttribute("numSocios", repo.findAllSocios().size());
            model.addAttribute("numInscripciones", repo.findAllInscripciones().size());
        } catch (Exception e) {
            // ignora si no está la BD aún
        }
        return "home"; // crea src/main/resources/templates/home.html (Thymeleaf) o ajusta a tu vista
    }
}
