package gm1_3.es.uco.pw.practica1.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alquileres")
public class AlquileresController {

    // TODO: inyectar repositorios/servicios de Alquiler, Embarcacion, Socio

    @GetMapping("/buscar-por-fecha")
    public ResponseEntity<?> buscarEmbarcacionPorFecha(@RequestParam String desde, @RequestParam String hasta) {
        // parsear fechas, buscar embarcaciones disponibles -> devolver lista
        return ResponseEntity.ok("Endpoint buscarEmbarcacionPorFecha (implementar)");
    }

    @PostMapping("/alquilar")
    public ResponseEntity<?> alquilarEmbarcacion(@RequestBody Object payload) {
        // procesar alquiler: validar fechas, plazas, crear reserva/alquiler
        return ResponseEntity.ok("Endpoint alquilarEmbarcacion (implementar)");
    }

    @GetMapping("/listar")
    public ResponseEntity<?> listarAlquileres() {
        // devolver lista de alquileres futuros
        return ResponseEntity.ok("Endpoint listarAlquileres (implementar)");
    }
}
