package com.medico.model;

import java.time.DayOfWeek;

public enum DiaSemana {
  LUNES,
  MARTES,
  MIERCOLES,
  JUEVES,
  VIERNES,
  SABADO,
  DOMINGO;

  /** Convierte java.time.DayOfWeek -> DiaSemana (en español). */
  public static DiaSemana from(DayOfWeek dow) {
    return switch (dow) {
      case MONDAY    -> LUNES;
      case TUESDAY   -> MARTES;
      case WEDNESDAY -> MIERCOLES;
      case THURSDAY  -> JUEVES;
      case FRIDAY    -> VIERNES;
      case SATURDAY  -> SABADO;
      case SUNDAY    -> DOMINGO;
    };
  }
}
