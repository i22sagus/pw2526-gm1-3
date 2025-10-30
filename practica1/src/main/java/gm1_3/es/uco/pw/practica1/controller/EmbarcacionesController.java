package gm1_3.es.uco.pw.practica1.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/embarcaciones")
public class EmbarcacionesController {

    // (TODO: inyectar el repositorio de embarcaciones y del repositorio de patrones/personas si existe)
    // private final EmbarcacionRepository embarcRepo;
    // public EmbarcacionesController(EmbarcacionRepository embarcRepo) { this.embarcRepo = embarcRepo; }

    @PostMapping("/alta")
    public ResponseEntity<?> darAltaEmbarcacion(@RequestBody Object payload) {
        // payload -> mapear a DTO/Entidad Embarcacion
        // validar y guardar con el repositorio
        return ResponseEntity.ok("Endpoint darAltaEmbarcacion (implementar)");
    }

    @PostMapping("/patron/alta")
    public ResponseEntity<?> darAltaPatron(@RequestBody Object payload) {
        // validar que no exista, insertar patrón
        return ResponseEntity.ok("Endpoint darAltaPatron (implementar)");
    }

    @PostMapping("/asociar-patron")
    public ResponseEntity<?> asociarPatron(@RequestParam String matricula, @RequestParam String dniPatron) {
        // lógica para asociar (o sustituir) patrón de una embarcación registrada
        return ResponseEntity.ok("Endpoint asociarPatron (implementar)");
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<?> consultarEmbarcacionesPorTipo(@PathVariable String tipo) {
        // filtrar embarcaciones por tipo y devolver lista
        return ResponseEntity.ok("Endpoint consultarEmbarcacionesPorTipo (implementar)");
    }
}
