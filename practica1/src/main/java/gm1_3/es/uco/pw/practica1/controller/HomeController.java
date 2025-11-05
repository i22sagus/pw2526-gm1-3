package gm1_3.es.uco.pw.practica1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionAlquilerReservaRepository;

@Controller
public class HomeController {

    private final SocioInscripcionRepository repo;
    private final PatronRepository patronRepo;
    private final EmbarcacionAlquilerReservaRepository embarcacionRepo;

    public HomeController(SocioInscripcionRepository repo, PatronRepository patronRepo, 
                         EmbarcacionAlquilerReservaRepository embarcacionRepo) {
        this.repo = repo;
        this.patronRepo = patronRepo;
        this.embarcacionRepo = embarcacionRepo;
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
            model.addAttribute("numPatrones", patronRepo.findAll().size());
            model.addAttribute("numEmbarcaciones", embarcacionRepo.findAllEmbarcaciones().size());
            model.addAttribute("numAlquileres", embarcacionRepo.findAllAlquileres().size());
            model.addAttribute("numActividades", embarcacionRepo.findAllReservas().size());
        } catch (Exception e) {
            // ignora si no está la BD aún
        }
        return "home"; // crea src/main/resources/templates/home.html (Thymeleaf) o ajusta a tu vista
    }
}
