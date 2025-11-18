// ================================================================================
// ARCHIVO: InscripcionesController.java
// PROPÓSITO: Controlador que gestiona la visualización de inscripciones y socios
// FUNCIONALIDAD: Lista todas las inscripciones con sus socios asociados,
//                muestra detalles de inscripciones individuales
// ================================================================================

package gm1_3.es.uco.pw.practica1.controller;

// Importaciones para trabajar con colecciones
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Importaciones de Spring Framework
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

// Importaciones de clases de dominio
import gm1_3.es.uco.pw.practica1.model.domain.Inscripcion;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
// Importaciones de repositorios
import gm1_3.es.uco.pw.practica1.model.repository.SocioInscripcionRepository;

// Anotación que marca esta clase como controlador Spring MVC
@Controller
// Define la ruta base /inscripciones para todos los métodos
@RequestMapping("/inscripciones")
public class InscripcionesController {

    // Repositorio para acceder a datos de socios e inscripciones (inyección de dependencia)
    @Autowired
    private SocioInscripcionRepository repository;

    /**
     * Método que lista todas las inscripciones junto con sus socios asociados
     * Agrupa los socios por inscripción y calcula estadísticas
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista que muestra la lista de inscripciones
     */
    @GetMapping
    public String listarInscripciones(Model model) {
        try {
            // Obtiene todas las inscripciones de la base de datos
            List<Inscripcion> inscripciones = repository.findAllInscripciones();
            
            // Crea una lista para almacenar las inscripciones con sus datos agregados
            List<Map<String, Object>> inscripcionesConSocios = new ArrayList<>();
            
            // Itera sobre cada inscripción
            for (Inscripcion inscripcion : inscripciones) {
                // Crea un mapa para almacenar los datos de esta inscripción
                Map<String, Object> inscripcionData = new HashMap<>();
                // Añade la inscripción al mapa
                inscripcionData.put("inscripcion", inscripcion);
                
                // Obtiene todos los socios de esta inscripción
                List<Socio> socios = repository.findSociosByInscripcion(inscripcion.getInscripcionId());
                // Añade la lista de socios al mapa
                inscripcionData.put("socios", socios);
                
                // Busca el socio titular (el primero que sea titular)
                Socio titular = socios.stream()
                    .filter(Socio::isEsTitular)
                    .findFirst()
                    .orElse(null);
                // Añade el titular al mapa
                inscripcionData.put("titular", titular);
                
                // Cuenta cuántos socios familiares (no titulares) hay
                long numFamiliares = socios.stream()
                    .filter(s -> !s.isEsTitular())
                    .count();
                // Añade el número de familiares al mapa
                inscripcionData.put("numFamiliares", numFamiliares);
                
                // Añade este mapa con los datos de la inscripción a la lista general
                inscripcionesConSocios.add(inscripcionData);
            }
            
            // Añade la lista de inscripciones con sus datos al modelo
            model.addAttribute("inscripcionesConSocios", inscripcionesConSocios);
            
        } catch (Exception e) {
            // Si ocurre algún error, muestra un mensaje de error
            model.addAttribute("error", "Error al cargar las inscripciones: " + e.getMessage());
        }
        
        // Devuelve la vista que muestra la lista de inscripciones
        return "inscripciones/list";
    }

    /**
     * Método que muestra los detalles de una inscripción específica
     * Incluye información del titular y los miembros familiares
     * @param id ID de la inscripción a consultar
     * @param model Modelo para pasar datos a la vista
     * @return nombre de la vista de detalles
     */
    @GetMapping("/{id}")
    public String verDetalleInscripcion(@PathVariable int id, Model model) {
        try {
            // Busca la inscripción por su ID
            Inscripcion inscripcion = repository.findInscripcionById(id);
            
            // Si no existe la inscripción, muestra un error
            if (inscripcion == null) {
                model.addAttribute("error", "No se encontró la inscripción con ID: " + id);
                return "inscripciones/list";
            }
            
            // Obtiene todos los socios de esta inscripción
            List<Socio> socios = repository.findSociosByInscripcion(id);
            
            // Busca el socio titular
            Socio titular = socios.stream()
                .filter(Socio::isEsTitular)
                .findFirst()
                .orElse(null);
            
            // Obtiene los socios familiares (todos excepto el titular)
            List<Socio> familiares = socios.stream()
                .filter(s -> !s.isEsTitular())
                .toList();
            
            // Añade la inscripción al modelo
            model.addAttribute("inscripcion", inscripcion);
            // Añade el titular al modelo
            model.addAttribute("titular", titular);
            // Añade los familiares al modelo
            model.addAttribute("familiares", familiares);
            // Añade el total de socios al modelo
            model.addAttribute("totalSocios", socios.size());
            
        } catch (Exception e) {
            // Si ocurre algún error, muestra un mensaje
            model.addAttribute("error", "Error al cargar los detalles: " + e.getMessage());
        }
        
        // Devuelve la vista de detalles
        return "inscripciones/detalle";
    }
}
