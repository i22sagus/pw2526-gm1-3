package gm1_3.es.uco.pw.practica1.controller;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gm1_3.es.uco.pw.practica1.model.domain.Alquiler;
import gm1_3.es.uco.pw.practica1.model.domain.Embarcacion;
import gm1_3.es.uco.pw.practica1.model.domain.Reserva;
import gm1_3.es.uco.pw.practica1.model.domain.Socio;
import gm1_3.es.uco.pw.practica1.model.repository.AlquilerRepository;
import gm1_3.es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import gm1_3.es.uco.pw.practica1.model.repository.ReservaRepository;
import gm1_3.es.uco.pw.practica1.model.repository.SocioRepository;

/**
* Controlador REST para gestión de actividades (reservas de un día).
* Implementa operaciones CRUD con respuestas JSON siguiendo el patrón de AlquileresApiController.
*/
@RestController
@RequestMapping("/api/actividades")
public class ActividadesApiController {

private final ReservaRepository reservaRepo;
private final EmbarcacionRepository embarcacionRepo;
private final SocioRepository socioRepo;
private final AlquilerRepository alquilerRepo;

public ActividadesApiController(ReservaRepository reservaRepo, EmbarcacionRepository embarcacionRepo,
SocioRepository socioRepo, AlquilerRepository alquilerRepo) {
this.reservaRepo = reservaRepo;
this.embarcacionRepo = embarcacionRepo;
this.socioRepo = socioRepo;
this.alquilerRepo = alquilerRepo;
}

/**
* API 1: Obtener la lista completa de reservas/actividades (GET)
* Ejemplo: GET /api/actividades
*/
@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<List<Reserva>> obtenerTodasLasActividades() {
List<Reserva> reservas = reservaRepo.findAllReservas();
return new ResponseEntity<>(reservas, HttpStatus.OK);
}

/**
* API 2: Obtener la lista de actividades futuras dada una fecha (GET)
* Ejemplo: GET /api/actividades/futuras?fecha=2024-12-15
*/
@GetMapping(value = "/futuras", params = "fecha", produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<List<Reserva>> obtenerActividadesFuturas(@RequestParam String fecha) {
LocalDate fechaReferencia = LocalDate.parse(fecha);
List<Reserva> reservas = reservaRepo.findAllReservas();
List<Reserva> reservasFuturas = reservas.stream()
.filter(res -> res.getFecha() != null && !res.getFecha().isBefore(fechaReferencia))
.toList();
return new ResponseEntity<>(reservasFuturas, HttpStatus.OK);
}

/**
* API 3: Obtener la información concreta de una actividad dado su identificador (GET)
* Ejemplo: GET /api/actividades/1
*/
@GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<?> obtenerActividadPorId(@PathVariable int id) {
Reserva reserva = reservaRepo.findReservaById(id);
if (reserva == null) {
return new ResponseEntity<>(HttpStatus.NOT_FOUND);
}
return new ResponseEntity<>(reserva, HttpStatus.OK);
}

/**
* API 4: Obtener las embarcaciones disponibles con patrón para una fecha específica (GET)
* Ejemplo: GET /api/actividades/disponibles?fecha=2024-12-15
*/
@GetMapping(value = "/disponibles", produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<?> obtenerEmbarcacionesDisponibles(
@RequestParam(required = false) String fecha,
@RequestParam(required = false) String desde,
@RequestParam(required = false) String hasta) {

LocalDate inicio;
LocalDate fin;

try {
if (fecha != null && !fecha.isBlank()) {
inicio = LocalDate.parse(fecha);
fin = inicio;
} else {
if (desde == null || hasta == null) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
inicio = LocalDate.parse(desde);
fin = LocalDate.parse(hasta);
}
} catch (Exception e) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}

if (fin.isBefore(inicio) || inicio.isBefore(LocalDate.now())) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}

List<Embarcacion> todasEmbarcaciones = embarcacionRepo.findAllEmbarcaciones();
List<Reserva> todasReservas = reservaRepo.findAllReservas();
List<Alquiler> todosAlquileres = alquilerRepo.findAllAlquileres();

// Filtrar embarcaciones con patrón y disponibles en todo el rango [inicio, fin]
List<Embarcacion> disponibles = todasEmbarcaciones.stream()
.filter(emb -> emb.getPatronId() != null && !emb.getPatronId().isEmpty())
.filter(emb -> {
// Verificar que no tenga reservas en el rango
boolean tieneReserva = todasReservas.stream()
.anyMatch(res -> res.getMatricula().equals(emb.getMatricula()) &&
!res.getFecha().isBefore(inicio) && !res.getFecha().isAfter(fin));

// Verificar que no esté alquilada en cualquier fecha del rango
boolean tieneAlquiler = todosAlquileres.stream()
.anyMatch(alq -> alq.getMatricula().equals(emb.getMatricula()) &&
!(fin.isBefore(alq.getFechaInicio()) || inicio.isAfter(alq.getFechaFin())));

return !tieneReserva && !tieneAlquiler;
})
.toList();

return new ResponseEntity<>(disponibles, HttpStatus.OK);
}

/**
* API 5: Crear una reserva de actividad (POST)
* Ejemplo: POST /api/actividades
* Body: {"dniSocio": "12345678A", "matricula": "ABC123", "fecha": "2024-12-20", "numPlazas": 5, "proposito": "Visita a isla"}
*/
@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<?> crearActividad(@RequestBody Map<String, Object> payload) {
String dniSocio = (String) payload.get("dniSocio");
String matricula = (String) payload.get("matricula");
String fechaStr = (String) payload.get("fecha");
Integer numPlazas = payload.get("numPlazas") != null ? ((Number) payload.get("numPlazas")).intValue() : null;
String proposito = (String) payload.get("proposito");
// Validar campos requeridos
if (dniSocio == null || matricula == null || fechaStr == null || numPlazas == null || proposito == null) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
// Validar socio existe
Socio socio = socioRepo.findSocioByDni(dniSocio);
if (socio == null) {
return new ResponseEntity<>(HttpStatus.NOT_FOUND);
}
// Validar que el socio sea mayor de edad
if (!esIndividuoMayorDeEdad(socio)) {
return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
}
// Validar embarcación existe
Embarcacion embarcacion = embarcacionRepo.findEmbarcacionByMatricula(matricula);
if (embarcacion == null) {
return new ResponseEntity<>(HttpStatus.NOT_FOUND);
}
// Validar que la embarcación tenga patrón asignado
if (embarcacion.getPatronId() == null || embarcacion.getPatronId().isEmpty()) {
return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
}
LocalDate fecha = LocalDate.parse(fechaStr);
// Validar que la fecha sea futura
if (fecha.isBefore(LocalDate.now())) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
// Validar disponibilidad de la embarcación en la fecha
if (!estaDisponibleEnFecha(matricula, fecha)) {
return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
}
// Validar número de plazas (restar 1 por el patrón)
int plazasDisponibles = embarcacion.getPlazas() - 1;
if (numPlazas < 1 || numPlazas > plazasDisponibles) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
// Calcular precio (40€ por persona)
float precioTotal = numPlazas * 40.0f;
// Generar ID único
int nuevoId = reservaRepo.findAllReservas().stream()
.mapToInt(Reserva::getReservaId)
.max()
.orElse(0) + 1;
// Crear reserva
Reserva nuevaReserva = new Reserva(nuevoId, dniSocio, matricula, fecha, numPlazas, proposito, precioTotal);
reservaRepo.addReserva(nuevaReserva);
return new ResponseEntity<>(nuevaReserva, HttpStatus.CREATED);
}

/**
* API 6: Cancelar una actividad que aún no se haya realizado (DELETE)
* Ejemplo: DELETE /api/actividades/1
*/
@DeleteMapping(value = "/{id}")
public ResponseEntity<Void> cancelarActividad(@PathVariable int id) {
Reserva reserva = reservaRepo.findReservaById(id);
if (reserva == null) {
return new ResponseEntity<>(HttpStatus.NOT_FOUND);
}
// Solo actividades futuras pueden cancelarse
if (reserva.getFecha().isBefore(LocalDate.now())) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
// Eliminar reserva
reservaRepo.deleteReserva(id);
return new ResponseEntity<>(HttpStatus.NO_CONTENT);
}

/**
* API 7: Modificar la fecha de una reserva futura a otra posterior (PATCH)
* Solo si la embarcación ya asignada está disponible en la nueva fecha solicitada.
* Ejemplo: PATCH /api/actividades/1/fecha
* Body: {"nuevaFecha": "2024-12-25"}
*/
@PatchMapping(value = "/{id}/fecha", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<?> modificarFechaReserva(@PathVariable int id, @RequestBody Map<String, Object> payload) {
String nuevaFechaStr = (String) payload.get("nuevaFecha");
if (nuevaFechaStr == null) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
Reserva reserva = reservaRepo.findReservaById(id);
if (reserva == null) {
return new ResponseEntity<>(HttpStatus.NOT_FOUND);
}
// Solo reservas futuras pueden modificarse
if (reserva.getFecha().isBefore(LocalDate.now())) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
LocalDate nuevaFecha = LocalDate.parse(nuevaFechaStr);
// La nueva fecha debe ser posterior a la actual
if (!nuevaFecha.isAfter(reserva.getFecha())) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
// Verificar que la embarcación esté disponible en la nueva fecha
if (!estaDisponibleEnFecha(reserva.getMatricula(), nuevaFecha)) {
return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_ENTITY);
}
// Actualizar fecha
reserva.setFecha(nuevaFecha);
reservaRepo.updateReserva(reserva);
return new ResponseEntity<>(reserva, HttpStatus.OK);
}

/**
* API 8: Modificar los datos de la reserva (descripción y número de plazas) (PATCH)
* En el caso del número de plazas, debe comprobarse que no exceda a la capacidad máxima de la embarcación asignada.
* Ejemplo: PATCH /api/actividades/1
* Body: {"proposito": "Nueva descripción", "numPlazas": 6}
*/
@PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<?> modificarDatosReserva(@PathVariable int id, @RequestBody Map<String, Object> payload) {
Reserva reserva = reservaRepo.findReservaById(id);
if (reserva == null) {
return new ResponseEntity<>(HttpStatus.NOT_FOUND);
}
// Solo reservas futuras pueden modificarse
if (reserva.getFecha().isBefore(LocalDate.now())) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
// Obtener embarcación para validar capacidad
Embarcacion embarcacion = embarcacionRepo.findEmbarcacionByMatricula(reserva.getMatricula());
if (embarcacion == null) {
return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
}
// Modificar propósito si proporcionado
String proposito = (String) payload.get("proposito");
if (proposito != null) {
reserva.setProposito(proposito);
}
// Modificar numPlazas si proporcionado
Integer numPlazas = payload.get("numPlazas") != null ? ((Number) payload.get("numPlazas")).intValue() : null;
if (numPlazas != null) {
int plazasDisponibles = embarcacion.getPlazas() - 1; // Restar 1 por el patrón
if (numPlazas < 1 || numPlazas > plazasDisponibles) {
return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
}
reserva.setPlazas(numPlazas);
// Recalcular precio (40€ por persona)
reserva.setPrecio(numPlazas * 40.0f);
}
reservaRepo.updateReserva(reserva);
return new ResponseEntity<>(reserva, HttpStatus.OK);
}

/**
* Método privado que verifica si una embarcación está disponible en una fecha específica.
*/
private boolean estaDisponibleEnFecha(String matricula, LocalDate fecha) {
List<Reserva> reservas = reservaRepo.findAllReservas();
boolean tieneReserva = reservas.stream()
.anyMatch(r -> r.getMatricula().equals(matricula) && r.getFecha().equals(fecha));
if (tieneReserva) return false;
List<Alquiler> alquileres = alquilerRepo.findAllAlquileres();
boolean tieneAlquiler = alquileres.stream()
.anyMatch(a -> a.getMatricula().equals(matricula) && 
a.getFechaInicio() != null && a.getFechaFin() != null &&
!fecha.isBefore(a.getFechaInicio()) && !fecha.isAfter(a.getFechaFin()));
return !tieneAlquiler;
}

/**
* Método privado que verifica si un socio es mayor de edad.
*/
private boolean esIndividuoMayorDeEdad(Socio socio) {
if (socio.getFechaNacimiento() == null) {
return false;
}
Period periodo = Period.between(socio.getFechaNacimiento(), LocalDate.now());
return periodo.getYears() >= 18;
}
}