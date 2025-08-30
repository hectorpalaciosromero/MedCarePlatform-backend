package com.medico.dto;

import java.time.LocalDate;
import java.util.List;

public class RecetaDTO {

    private Long id;
    private Long pacienteId;
    private Long medicoId;
    private LocalDate fechaEmision;
    private LocalDate fechaCaducidad;

    // Lista de ítems (medicamentos/dosis/frecuencia)
    private List<ItemRecetaDTO> items;

    private String indicaciones;   
    private String observaciones;  

    // ====== Getters & Setters ======
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

    public Long getMedicoId() { return medicoId; }
    public void setMedicoId(Long medicoId) { this.medicoId = medicoId; }

    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }

    public LocalDate getFechaCaducidad() { return fechaCaducidad; }
    public void setFechaCaducidad(LocalDate fechaCaducidad) { this.fechaCaducidad = fechaCaducidad; }

    public List<ItemRecetaDTO> getItems() { return items; }
    public void setItems(List<ItemRecetaDTO> items) { this.items = items; }

    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String indicaciones) { this.indicaciones = indicaciones; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
