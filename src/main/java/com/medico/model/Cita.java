package com.medico.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
  name = "citas",
  uniqueConstraints = @UniqueConstraint(
    name = "uk_medico_fecha_hora",
    columnNames = {"medico_id","fecha","hora"}
  ),
  indexes = {
    @Index(name = "idx_paciente_fecha", columnList = "paciente_id,fecha"),
    @Index(name = "idx_medico_fecha", columnList = "medico_id,fecha")
  }
)
public class Cita {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private LocalDate fecha;

  @Column(nullable = false)
  private LocalTime hora;

  @ManyToOne @JoinColumn(name = "paciente_id", nullable = false)
  private Paciente paciente;

  @ManyToOne @JoinColumn(name = "medico_id", nullable = false)
  private Medico medico;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private EstadoCita estado;

  @Column(length = 1000)
  private String motivo;

  @Column(precision = 10, scale = 2)
  private BigDecimal tarifaAplicada;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public BigDecimal getTarifaAplicada() {
        return tarifaAplicada;
    }

    public void setTarifaAplicada(BigDecimal tarifaAplicada) {
        this.tarifaAplicada = tarifaAplicada;
    }
}