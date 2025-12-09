/*
 * ================================================================================
 * ARCHIVO: HomeController.java
 * PROPÓSITO: Controlador que gestiona la página de inicio de la aplicación.
 * FUNCIONALIDAD: Proporciona estadísticas generales del sistema incluyendo número 
 *                de socios, inscripciones, patrones, embarcaciones, alquileres y actividades.
 * ================================================================================
 */

package gm1_3.es.uco.pw.practica1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import gm1_3.es.uco.pw.practica1.model.repository.SocioRepository;
import gm1_3.es.uco.pw.practica1.model.repository.InscripcionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.PatronRepository;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.AlquilerRepository;
import gm1_3.es.uco.pw.practica1.model.repository.ReservaRepository;

@Controller
public class HomeController {

    private final SocioRepository socioRepo;
    private final InscripcionRepository inscripcionRepo;
    private final PatronRepository patronRepo;
    private final EmbarcacionRepository embarcacionRepo;
    private final AlquilerRepository alquilerRepo;
    private final ReservaRepository reservaRepo;

    /**
     * Constructor que recibe los repositorios separados como parámetros.
     */
    public HomeController(SocioRepository socioRepo, InscripcionRepository inscripcionRepo,
                         PatronRepository patronRepo, EmbarcacionRepository embarcacionRepo,
                         AlquilerRepository alquilerRepo, ReservaRepository reservaRepo) {
        this.socioRepo = socioRepo;
        this.inscripcionRepo = inscripcionRepo;
        this.patronRepo = patronRepo;
        this.embarcacionRepo = embarcacionRepo;
        this.alquilerRepo = alquilerRepo;
        this.reservaRepo = reservaRepo;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("message", "Bienvenido - HomeController");
        try {
            model.addAttribute("numSocios", socioRepo.findAllSocios().size());
            model.addAttribute("numInscripciones", inscripcionRepo.findAllInscripciones().size());
            model.addAttribute("numPatrones", patronRepo.findAll().size());
            model.addAttribute("numEmbarcaciones", embarcacionRepo.findAllEmbarcaciones().size());
            model.addAttribute("numAlquileres", alquilerRepo.findAllAlquileres().size());
            model.addAttribute("numActividades", reservaRepo.findAllReservas().size());
        } catch (Exception e) {
            System.err.println("Error al cargar estadísticas del home: " + e.getMessage());
        }
        return "home";
    }
}
