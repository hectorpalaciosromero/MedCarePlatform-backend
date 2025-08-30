package com.medico.dto;

import java.time.LocalDate;
import java.util.List;

public class RecetaRequest {
  private Long pacienteId;
  private Long medicoId;
  private LocalDate fechaEmision;
  private LocalDate fechaCaducidad;
  private List<Item> items;

  public static class Item {
    private Long medicamentoId;
    private String dosis;
    private String frecuencia;

    public Long getMedicamentoId() { return medicamentoId; }
    public void setMedicamentoId(Long medicamentoId) { this.medicamentoId = medicamentoId; }
    public String getDosis() { return dosis; }
    public void setDosis(String dosis) { this.dosis = dosis; }
    public String getFrecuencia() { return frecuencia; }
    public void setFrecuencia(String frecuencia) { this.frecuencia = frecuencia; }
  }

  public Long getPacienteId() { return pacienteId; }
  public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
  public Long getMedicoId() { return medicoId; }
  public void setMedicoId(Long medicoId) { this.medicoId = medicoId; }
  public LocalDate getFechaEmision() { return fechaEmision; }
  public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }
  public LocalDate getFechaCaducidad() { return fechaCaducidad; }
  public void setFechaCaducidad(LocalDate fechaCaducidad) { this.fechaCaducidad = fechaCaducidad; }
  public List<Item> getItems() { return items; }
  public void setItems(List<Item> items) { this.items = items; }
}
