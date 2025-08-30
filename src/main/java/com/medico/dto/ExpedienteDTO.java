package com.medico.dto;

import java.util.List;

public class ExpedienteDTO {
    private Long id;
    private Long pacienteId;
    private String pacienteNombre;
    private String tipoSangre;
    private Double altura;
    private Double peso;
    private String condicionesCronicas;
    private List<EntradaExpedienteDTO> entradas; 

    public ExpedienteDTO() {}

    public ExpedienteDTO(Long id, Long pacienteId, String pacienteNombre,
                         String tipoSangre, Double altura, Double peso, String condicionesCronicas) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.pacienteNombre = pacienteNombre;
        this.tipoSangre = tipoSangre;
        this.altura = altura;
        this.peso = peso;
        this.condicionesCronicas = condicionesCronicas;
    }

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

    public String getPacienteNombre() { return pacienteNombre; }
    public void setPacienteNombre(String pacienteNombre) { this.pacienteNombre = pacienteNombre; }

    public String getTipoSangre() { return tipoSangre; }
    public void setTipoSangre(String tipoSangre) { this.tipoSangre = tipoSangre; }

    public Double getAltura() { return altura; }
    public void setAltura(Double altura) { this.altura = altura; }

    public Double getPeso() { return peso; }
    public void setPeso(Double peso) { this.peso = peso; }

    public String getCondicionesCronicas() { return condicionesCronicas; }
    public void setCondicionesCronicas(String condicionesCronicas) { this.condicionesCronicas = condicionesCronicas; }

    public List<EntradaExpedienteDTO> getEntradas() { return entradas; }
    public void setEntradas(List<EntradaExpedienteDTO> entradas) { this.entradas = entradas; }
}
