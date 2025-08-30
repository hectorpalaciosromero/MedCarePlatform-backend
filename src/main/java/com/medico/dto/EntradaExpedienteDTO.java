package com.medico.dto;

public class EntradaExpedienteDTO {
    private Long id;
    private Long expedienteId;   
    private Long medicoId;       

    private String fecha;        
    private String tipo;         
    private String titulo;
    private String descripcion;
    private String notas;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getExpedienteId() { return expedienteId; }
    public void setExpedienteId(Long expedienteId) { this.expedienteId = expedienteId; }

    public Long getMedicoId() { return medicoId; }
    public void setMedicoId(Long medicoId) { this.medicoId = medicoId; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
