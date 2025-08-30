package com.medico.dto;

import com.medico.model.EstadoCita;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class CitaRequest {
  private Long pacienteId;
  private Long medicoId;
  private LocalDate fecha;
  private LocalTime hora;
  private EstadoCita estado;
  private String motivo;
  private BigDecimal tarifaAplicada;

  public Long getPacienteId() { return pacienteId; }
  public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

  public Long getMedicoId() { return medicoId; }
  public void setMedicoId(Long medicoId) { this.medicoId = medicoId; }

  public LocalDate getFecha() { return fecha; }
  public void setFecha(LocalDate fecha) { this.fecha = fecha; }

  public LocalTime getHora() { return hora; }
  public void setHora(LocalTime hora) { this.hora = hora; }

  public EstadoCita getEstado() { return estado; }
  public void setEstado(EstadoCita estado) { this.estado = estado; }

  public String getMotivo() { return motivo; }
  public void setMotivo(String motivo) { this.motivo = motivo; }

  public BigDecimal getTarifaAplicada() { return tarifaAplicada; }
  public void setTarifaAplicada(BigDecimal tarifaAplicada) { this.tarifaAplicada = tarifaAplicada; }
}
