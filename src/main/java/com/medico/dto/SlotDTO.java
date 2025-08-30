package com.medico.dto;

public class SlotDTO {
  private String hora;
  private boolean disponible;

  public SlotDTO() {}

  public SlotDTO(String hora, boolean disponible) {
    this.hora = hora;
    this.disponible = disponible;
  }

  public String getHora() { return hora; }
  public void setHora(String hora) { this.hora = hora; }

  public boolean isDisponible() { return disponible; }
  public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
