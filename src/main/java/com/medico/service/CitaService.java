package com.medico.service;

import com.medico.dto.CitaDTO;
import com.medico.model.Cita;
import com.medico.model.EstadoCita;
import com.medico.repository.CitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class CitaService {

  @Autowired private CitaRepository citaRepository;
  @Autowired private HorarioAtencionService horarioService;

  public List<Cita> findAll() { return citaRepository.findAll(); }
  public Optional<Cita> findById(Long id) { return citaRepository.findById(id); }
  public List<Cita> findByPacienteId(Long pacienteId) { return citaRepository.findByPacienteId(pacienteId); }
  public List<Cita> findByMedicoId(Long medicoId) { return citaRepository.findByMedicoId(medicoId); }
  public List<Cita> findByMedicoIdAndFecha(Long medicoId, LocalDate fecha) { return citaRepository.findByMedicoIdAndFecha(medicoId, fecha); }
  public boolean existsByMedicoIdAndFechaAndHora(Long medicoId, LocalDate fecha, LocalTime hora) { return citaRepository.existsByMedicoIdAndFechaAndHora(medicoId, fecha, hora); }
  public Cita save(Cita cita) { return citaRepository.save(cita); }
  public void deleteById(Long id) { citaRepository.deleteById(id); }

  public boolean medicoTrabajaEn(Long medicoId, LocalDate fecha, LocalTime hora) {
    return horarioService.medicoTrabajaEn(medicoId, fecha, hora);
  }

  public boolean medicoOcupado(Long medicoId, LocalDate fecha, LocalTime hora) {
    return citaRepository.existsByMedicoIdAndFechaAndHora(medicoId, fecha, hora);
  }

  public boolean canCancelCita(Long citaId) {
    return citaRepository.findById(citaId)
      .filter(c -> c.getEstado() == EstadoCita.PROGRAMADA)
      .map(c -> LocalDateTime.of(c.getFecha(), c.getHora()).minusHours(2).isAfter(LocalDateTime.now()))
      .orElse(false);
  }

  public boolean hasReachedDailyLimit(Long pacienteId, LocalDate fecha) {
    return citaRepository.countByPacienteIdAndFecha(pacienteId, fecha) >= 3;
  }

  public long contarCitasPorFecha(LocalDate fecha) { return citaRepository.countByFecha(fecha); }

  public long contarCitasCompletadasEsteMes() {
    LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
    LocalDate finMes    = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
    return citaRepository.countByEstadoAndFechaBetween(EstadoCita.COMPLETADA, inicioMes, finMes);
  }

  public long contarCitasCanceladasEsteMes() {
    LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
    LocalDate finMes    = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
    return citaRepository.countByEstadoAndFechaBetween(EstadoCita.CANCELADA, inicioMes, finMes);
  }

  public List<CitaDTO> findAllAsDto() { return citaRepository.findAllAsDto(); }
}
