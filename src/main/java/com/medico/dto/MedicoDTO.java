package com.medico.dto;

import com.medico.model.Especialidad;
import com.medico.model.EstadoDoctor;
import java.math.BigDecimal;
import java.util.List;

public record MedicoDTO(
    Long id,
    String nombre,
    String apellido,
    String numeroLicencia,
    String telefono,
    String email,
    Especialidad especialidad,
    EstadoDoctor estado,
    Boolean disponible,
    BigDecimal tarifaConsulta,
    List<HorarioDTO> horarios 
) {}
