package com.medico.controller;

import com.medico.dto.SlotDTO;
import com.medico.model.Cita;
import com.medico.model.DiaSemana;
import com.medico.model.HorarioAtencion;
import com.medico.service.CitaService;
import com.medico.service.HorarioAtencionService;
import com.medico.service.MedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/horarios")
public class HorarioAtencionController {

  @Autowired private HorarioAtencionService horarioService;
  @Autowired private MedicoService medicoService;
  @Autowired private CitaService citaService;

  // ---------- CRUD de horarios ----------
  @GetMapping(value = "/medico/{medicoId}", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
  public List<HorarioAtencion> getHorariosByMedico(@PathVariable Long medicoId) {
    return horarioService.findByMedicoId(medicoId);
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
  public ResponseEntity<?> create(@RequestBody HorarioAtencion h) {
    if (h.getMedico() == null || h.getMedico().getId() == null || !medicoService.existsById(h.getMedico().getId()))
      return ResponseEntity.badRequest().body("Médico no existe");
    if (h.getDia() == null) return ResponseEntity.badRequest().body("Día es obligatorio");

    try {
      horarioService.validarRangoBasico(h.getHoraInicio(), h.getHoraFin());
      horarioService.validarSinTraslapes(h.getMedico().getId(), h.getDia(), h.getHoraInicio(), h.getHoraFin(), null);
    } catch (IllegalArgumentException ex) {
      return ResponseEntity.unprocessableEntity().body(ex.getMessage());
    }

    return ResponseEntity.ok(horarioService.save(h));
  }

  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
  public ResponseEntity<?> update(@PathVariable Long id, @RequestBody HorarioAtencion body) {
    if (!horarioService.existsById(id)) return ResponseEntity.notFound().build();
    if (body.getMedico() == null || body.getMedico().getId() == null || !medicoService.existsById(body.getMedico().getId()))
      return ResponseEntity.badRequest().body("Médico no existe");
    if (body.getDia() == null) return ResponseEntity.badRequest().body("Día es obligatorio");

    try {
      horarioService.validarRangoBasico(body.getHoraInicio(), body.getHoraFin());
      horarioService.validarSinTraslapes(body.getMedico().getId(), body.getDia(), body.getHoraInicio(), body.getHoraFin(), id);
    } catch (IllegalArgumentException ex) {
      return ResponseEntity.unprocessableEntity().body(ex.getMessage());
    }

    body.setId(id);
    return ResponseEntity.ok(horarioService.save(body));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
  public ResponseEntity<?> deleteHorario(@PathVariable Long id) {
    if (!horarioService.existsById(id)) return ResponseEntity.notFound().build();
    horarioService.deleteById(id);
    return ResponseEntity.ok().build();
  }

  // ---------- Endpoint de SLOTS ----------

  private LocalDate parseFechaFlexible(String s) {
    if (s == null) throw new IllegalArgumentException("fecha obligatoria");
    try {
      return LocalDate.parse(s); // ISO yyyy-MM-dd
    } catch (DateTimeParseException e) {
      DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
      return LocalDate.parse(s, f);
    }
  }

  /**
   * GET /api/horarios/medico/{medicoId}/slots?fecha=2025-09-01&duracion=30
   * Devuelve [{hora:"08:00",disponible:true}, ...]
   */
  @GetMapping(value="/medico/{medicoId}/slots", produces=MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO') or hasRole('PACIENTE')")
  public ResponseEntity<List<SlotDTO>> getSlots(
      @PathVariable Long medicoId,
      @RequestParam String fecha,
      @RequestParam(defaultValue = "30") int duracion
  ) {
    LocalDate f = parseFechaFlexible(fecha);

    var generados = horarioService.generarSlots(medicoId, f, duracion);
    var ocupadas = citaService.findByMedicoIdAndFecha(medicoId, f)
        .stream().map(Cita::getHora).toList();

    var result = generados.stream()
        .map(t -> new SlotDTO(t.toString(), !ocupadas.contains(t)))
        .toList();

    return ResponseEntity.ok(result);
  }

  /** Helper: ¿el médico trabaja ese día? */
  @GetMapping(value="/medico/{medicoId}/trabaja", produces=MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO') or hasRole('PACIENTE')")
  public ResponseEntity<Boolean> trabajaEseDia(
      @PathVariable Long medicoId,
      @RequestParam String fecha
  ) {
    LocalDate f = parseFechaFlexible(fecha);
    DiaSemana dia = DiaSemana.from(f.getDayOfWeek());
    boolean trabaja = !horarioService.findByMedicoIdAndDia(medicoId, dia).isEmpty();
    return ResponseEntity.ok(trabaja);
  }
}
