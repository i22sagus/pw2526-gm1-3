package gm1_3.es.uco.pw.practica1.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import gm1_3.es.uco.pw.practica1.model.domain.Inscripcion;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;

/**
 * Controlador para gestionar las inscripciones del club náutico.
 * Permite listar todas las inscripciones y ver detalles de cada una.
 */
@Controller
@RequestMapping("/inscripciones")
public class InscripcionesController {

    @Autowired
    private SocioInscripcionRepository repository;

    /**
     * Muestra el listado de todas las inscripciones con información resumida de sus miembros.
     * 
     * @param model Modelo para pasar datos a la vista
     * @return Vista de listado de inscripciones
     */
    @GetMapping
    public String listarInscripciones(Model model) {
        try {
            // Obtener todas las inscripciones
            List<Inscripcion> inscripciones = repository.findAllInscripciones();
            
            // Crear una lista de mapas con información de inscripción y sus socios
            List<Map<String, Object>> inscripcionesConSocios = new ArrayList<>();
            
            for (Inscripcion inscripcion : inscripciones) {
                Map<String, Object> inscripcionData = new HashMap<>();
                inscripcionData.put("inscripcion", inscripcion);
                
                // Obtener los socios de esta inscripción
                List<Socio> socios = repository.findSociosByInscripcion(inscripcion.getInscripcionId());
                inscripcionData.put("socios", socios);
                
                // Encontrar el titular
                Socio titular = socios.stream()
                    .filter(Socio::isEsTitular)
                    .findFirst()
                    .orElse(null);
                inscripcionData.put("titular", titular);
                
                // Contar familiares (socios no titulares)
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
     * Muestra los detalles completos de una inscripción específica,
     * incluyendo toda la información de los socios asociados.
     * 
     * @param id ID de la inscripción
     * @param model Modelo para pasar datos a la vista
     * @return Vista de detalles de la inscripción
     */
    @GetMapping("/{id}")
    public String verDetalleInscripcion(@PathVariable int id, Model model) {
        try {
            // Obtener la inscripción
            Inscripcion inscripcion = repository.findInscripcionById(id);
            
            if (inscripcion == null) {
                model.addAttribute("error", "No se encontró la inscripción con ID: " + id);
                return "inscripciones/list";
            }
            
            // Obtener todos los socios de esta inscripción
            List<Socio> socios = repository.findSociosByInscripcion(id);
            
            // Separar titular y familiares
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
}
