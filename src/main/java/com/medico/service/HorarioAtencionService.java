package com.medico.service;

import com.medico.model.DiaSemana;
import com.medico.model.HorarioAtencion;
import com.medico.repository.HorarioAtencionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class HorarioAtencionService {

  @Autowired private HorarioAtencionRepository horarioRepo;

  public List<HorarioAtencion> findByMedicoId(Long medicoId) {
    return horarioRepo.findByMedicoId(medicoId);
  }

  public List<HorarioAtencion> findByMedicoIdAndDia(Long medicoId, DiaSemana dia) {
    return horarioRepo.findByMedicoIdAndDia(medicoId, dia);
  }

  public boolean existsById(Long id) { return horarioRepo.existsById(id); }

  public HorarioAtencion save(HorarioAtencion h) { return horarioRepo.save(h); }

  public void deleteById(Long id) { horarioRepo.deleteById(id); }

  public boolean medicoTrabajaEn(Long medicoId, LocalDate fecha, LocalTime hora) {
    DiaSemana dia = DiaSemana.from(fecha.getDayOfWeek());
    List<HorarioAtencion> rangos = horarioRepo.findByMedicoIdAndDia(medicoId, dia);
    return rangos.stream().anyMatch(r ->
        !hora.isBefore(r.getHoraInicio()) && hora.isBefore(r.getHoraFin())
    );
  }

  /** Genera slots cada 'duracionMin' dentro de los rangos del día (ordenados). */
  public List<LocalTime> generarSlots(Long medicoId, LocalDate fecha, int duracionMin) {
    DiaSemana dia = DiaSemana.from(fecha.getDayOfWeek());
    List<HorarioAtencion> rangos = horarioRepo.findByMedicoIdAndDia(medicoId, dia);
    rangos.sort(Comparator.comparing(HorarioAtencion::getHoraInicio));

    List<LocalTime> slots = new ArrayList<>();
    LocalTime ahora = LocalDate.now().equals(fecha) ? LocalTime.now() : null;

    for (HorarioAtencion r : rangos) {
      LocalTime t = r.getHoraInicio();
      while (!t.plusMinutes(duracionMin).isAfter(r.getHoraFin())) {
        if (ahora == null || !t.isBefore(ahora)) slots.add(t);
        t = t.plusMinutes(duracionMin);
      }
    }
    return slots;
  }

  public void validarRangoBasico(LocalTime inicio, LocalTime fin) {
    if (inicio == null || fin == null) throw new IllegalArgumentException("Hora de inicio/fin obligatorias");
    if (!inicio.isBefore(fin)) throw new IllegalArgumentException("La hora de inicio debe ser menor a la hora de fin");
  }

  public void validarSinTraslapes(Long medicoId, DiaSemana dia, LocalTime inicio, LocalTime fin, Long ignoreId) {
    List<HorarioAtencion> existentes = horarioRepo.findByMedicoIdAndDia(medicoId, dia);
    for (HorarioAtencion e : existentes) {
      if (ignoreId != null && e.getId().equals(ignoreId)) continue;
      boolean traslape = inicio.isBefore(e.getHoraFin()) && fin.isAfter(e.getHoraInicio());
      if (traslape) throw new IllegalArgumentException("El rango se traslapa con otro existente: " +
          e.getHoraInicio() + " - " + e.getHoraFin());
    }
  }
}
