package com.medico.dto;

public class PersonaMiniDto {
  public Long id;
  public String nombre;
  public String apellido;
  public PersonaMiniDto(Long id, String nombre, String apellido) {
    this.id = id; this.nombre = nombre; this.apellido = apellido;
  }
}
