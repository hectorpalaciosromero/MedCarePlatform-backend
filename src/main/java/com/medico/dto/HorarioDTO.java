package com.medico.dto;

import com.medico.model.DiaSemana;
import java.time.LocalTime;

public record HorarioDTO(
    Long id,
    DiaSemana dia,
    LocalTime horaInicio,
    LocalTime horaFin
) {}
