package com.medico.controller;

import com.medico.dto.CitaDTO;
import com.medico.dto.CitaRequest;
import com.medico.model.Cita;
import com.medico.model.EstadoCita;
import com.medico.repository.MedicoRepository;
import com.medico.repository.PacienteRepository;
import com.medico.service.CitaService;
import com.medico.service.HorarioAtencionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/citas")
public class CitaController {

  @Autowired private CitaService citaService;
  @Autowired private HorarioAtencionService horarioService;
  @Autowired private PacienteRepository pacienteRepository;
  @Autowired private MedicoRepository   medicoRepository;

  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
  public ResponseEntity<List<CitaDTO>> getAllCitas() {
    return ResponseEntity.ok(citaService.findAllAsDto());
  }

  @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO') or hasRole('PACIENTE')")
  public ResponseEntity<CitaDTO> getCitaById(@PathVariable Long id) {
    Optional<Cita> opt = citaService.findById(id);
    if (opt.isEmpty()) return ResponseEntity.notFound().build();

    Cita c = opt.get();
    CitaDTO dto = new CitaDTO(
      c.getId(), c.getFecha(), c.getHora(),
      c.getPaciente() != null ? c.getPaciente().getId() : null,
      c.getPaciente() != null ? c.getPaciente().getNombre() : null,
      c.getMedico()   != null ? c.getMedico().getId()   : null,
      c.getMedico()   != null ? c.getMedico().getNombre() : null,
      c.getEstado()   != null ? c.getEstado().name() : null,
      c.getMotivo(), c.getTarifaAplicada()
    );
    return ResponseEntity.ok(dto);
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('PACIENTE')")
  public ResponseEntity<?> createCita(@RequestBody CitaRequest body) {
    if (body.getPacienteId() == null || body.getMedicoId() == null || body.getFecha() == null || body.getHora() == null)
      return ResponseEntity.badRequest().body("Paciente, médico, fecha y hora son obligatorios");

    LocalDateTime fh = LocalDateTime.of(body.getFecha(), body.getHora());
    if (fh.isBefore(LocalDateTime.now()))
      return ResponseEntity.unprocessableEntity().body("No se puede agendar en el pasado");

    if (citaService.hasReachedDailyLimit(body.getPacienteId(), body.getFecha()))
      return ResponseEntity.badRequest().body("Límite de 3 citas por día alcanzado");

    if (!horarioService.medicoTrabajaEn(body.getMedicoId(), body.getFecha(), body.getHora()))
      return ResponseEntity.unprocessableEntity().body("Fuera del horario laboral del médico");

    if (citaService.existsByMedicoIdAndFechaAndHora(body.getMedicoId(), body.getFecha(), body.getHora()))
      return ResponseEntity.status(409).body("El médico no está disponible en ese horario");

    var paciente = pacienteRepository.findById(body.getPacienteId()).orElse(null);
    var medico   = medicoRepository.findById(body.getMedicoId()).orElse(null);
    if (paciente == null) return ResponseEntity.badRequest().body("Paciente no encontrado");
    if (medico == null)   return ResponseEntity.badRequest().body("Médico no encontrado");

    Cita c = new Cita();
    c.setFecha(body.getFecha());
    c.setHora(body.getHora());
    c.setMotivo(body.getMotivo());
    c.setTarifaAplicada(body.getTarifaAplicada());
    c.setEstado(body.getEstado() != null ? body.getEstado() : EstadoCita.PROGRAMADA);
    c.setPaciente(paciente);
    c.setMedico(medico);

    Cita saved = citaService.save(c);

    CitaDTO dto = new CitaDTO(
      saved.getId(), saved.getFecha(), saved.getHora(),
      saved.getPaciente().getId(), saved.getPaciente().getNombre(),
      saved.getMedico().getId(),   saved.getMedico().getNombre(),
      saved.getEstado().name(), saved.getMotivo(), saved.getTarifaAplicada()
    );
    return ResponseEntity.ok(dto);
  }

  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO') or hasRole('PACIENTE')")
  public ResponseEntity<?> updateCita(@PathVariable Long id, @RequestBody CitaRequest body) {
    Optional<Cita> opt = citaService.findById(id);
    if (opt.isEmpty()) return ResponseEntity.notFound().build();
    Cita c = opt.get();

    if (body.getPacienteId() != null) {
      var p = pacienteRepository.findById(body.getPacienteId()).orElse(null);
      if (p == null) return ResponseEntity.badRequest().body("Paciente no encontrado");
      c.setPaciente(p);
    }
    if (body.getMedicoId() != null) {
      var m = medicoRepository.findById(body.getMedicoId()).orElse(null);
      if (m == null) return ResponseEntity.badRequest().body("Médico no encontrado");
      c.setMedico(m);
    }
    if (body.getFecha() != null) c.setFecha(body.getFecha());
    if (body.getHora()  != null) c.setHora(body.getHora());
    if (body.getMotivo()!= null) c.setMotivo(body.getMotivo());
    if (body.getTarifaAplicada()!= null) c.setTarifaAplicada(body.getTarifaAplicada());
    if (body.getEstado()!= null) c.setEstado(body.getEstado());

    Long mid = c.getMedico().getId();
    var f = c.getFecha();
    var h = c.getHora();

    if (LocalDateTime.of(f,h).isBefore(LocalDateTime.now()))
      return ResponseEntity.unprocessableEntity().body("No se puede agendar en el pasado");

    if (!horarioService.medicoTrabajaEn(mid, f, h))
      return ResponseEntity.unprocessableEntity().body("Fuera del horario laboral del médico");

    // disponible excluyéndose a sí misma
    if (citaService.findByMedicoIdAndFecha(mid, f).stream()
        .anyMatch(x -> x.getHora().equals(h) && !x.getId().equals(id)))
      return ResponseEntity.status(409).body("El médico no está disponible en ese horario");

    Cita saved = citaService.save(c);
    CitaDTO dto = new CitaDTO(
      saved.getId(), saved.getFecha(), saved.getHora(),
      saved.getPaciente().getId(), saved.getPaciente().getNombre(),
      saved.getMedico().getId(),   saved.getMedico().getNombre(),
      saved.getEstado().name(), saved.getMotivo(), saved.getTarifaAplicada()
    );
    return ResponseEntity.ok(dto);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('PACIENTE')")
  public ResponseEntity<?> cancelCita(@PathVariable Long id) {
    Optional<Cita> citaOpt = citaService.findById(id);
    if (citaOpt.isEmpty()) return ResponseEntity.notFound().build();

    if (!citaService.canCancelCita(id))
      return ResponseEntity.badRequest().body("La cita solo puede cancelarse con al menos 2 horas de anticipación y en estado PROGRAMADA");

    Cita cita = citaOpt.get();
    cita.setEstado(EstadoCita.CANCELADA);
    citaService.save(cita);
    return ResponseEntity.ok().build();
  }

  @GetMapping("/paciente/{pacienteId}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO') or hasRole('PACIENTE')")
  public List<Cita> getCitasByPaciente(@PathVariable Long pacienteId) {
    return citaService.findByPacienteId(pacienteId);
  }

  @GetMapping("/medico/{medicoId}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
  public List<Cita> getCitasByMedico(@PathVariable Long medicoId) {
    return citaService.findByMedicoId(medicoId);
  }

  @GetMapping("/disponibilidad")
  public ResponseEntity<?> checkDisponibilidad(
      @RequestParam Long medicoId,
      @RequestParam String fecha,
      @RequestParam String hora) {
    LocalDate fechaDate = LocalDate.parse(fecha);
    LocalTime horaTime  = LocalTime.parse(hora);
    boolean disponible = !citaService.existsByMedicoIdAndFechaAndHora(medicoId, fechaDate, horaTime);
    return ResponseEntity.ok(disponible);
  }
}
