package com.medico.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "medicos")
public class Medico {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nombre;
  private String apellido;

  @Column(unique = true)
  private String numeroLicencia;

  private String telefono;
  private String email;

  @Enumerated(EnumType.STRING)
  private Especialidad especialidad;

  @Enumerated(EnumType.STRING)
  private EstadoDoctor estado;

  private Boolean disponible;
  private BigDecimal tarifaConsulta;

  @OneToOne
  @JoinColumn(name = "user_id", referencedColumnName = "id")
  private User usuario;

  @OneToMany(
      mappedBy = "medico",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY)
  @com.fasterxml.jackson.annotation.JsonManagedReference
  private List<HorarioAtencion> horarios = new java.util.ArrayList<>();

  // helper para mantener la relación bidireccional
  public void addHorario(HorarioAtencion h) {
    horarios.add(h);
    h.setMedico(this);
  }
  public void removeHorario(HorarioAtencion h) {
    horarios.remove(h);
    h.setMedico(null);
  }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getNumeroLicencia() {
        return numeroLicencia;
    }

    public void setNumeroLicencia(String numeroLicencia) {
        this.numeroLicencia = numeroLicencia;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }

    public EstadoDoctor getEstado() {
        return estado;
    }

    public void setEstado(EstadoDoctor estado) {
        this.estado = estado;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }

    public BigDecimal getTarifaConsulta() {
        return tarifaConsulta;
    }

    public void setTarifaConsulta(BigDecimal tarifaConsulta) {
        this.tarifaConsulta = tarifaConsulta;
    }

    public User getUsuario() {
        return usuario;
    }

    public void setUsuario(User usuario) {
        this.usuario = usuario;
    }

    public List<HorarioAtencion> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<HorarioAtencion> horarios) {
        this.horarios = horarios;
    }
}