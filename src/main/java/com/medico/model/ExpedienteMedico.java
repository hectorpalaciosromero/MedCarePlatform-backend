package com.medico.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "expedientes_medicos")
public class ExpedienteMedico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "paciente_id", referencedColumnName = "id")
    private Paciente paciente;

    private String tipoSangre;
    private Double altura;
    private Double peso;
    private String condicionesCronicas;

    @OneToMany(mappedBy = "expediente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<EntradaExpediente> entradas;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public String getTipoSangre() {
        return tipoSangre;
    }

    public void setTipoSangre(String tipoSangre) {
        this.tipoSangre = tipoSangre;
    }

    public Double getAltura() {
        return altura;
    }

    public void setAltura(Double altura) {
        this.altura = altura;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(Double peso) {
        this.peso = peso;
    }

    public String getCondicionesCronicas() {
        return condicionesCronicas;
    }

    public void setCondicionesCronicas(String condicionesCronicas) {
        this.condicionesCronicas = condicionesCronicas;
    }

    public List<EntradaExpediente> getEntradas() {
        return entradas;
    }

    public void setEntradas(List<EntradaExpediente> entradas) {
        this.entradas = entradas;
    }
}