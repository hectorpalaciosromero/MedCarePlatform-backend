package com.medico.dto;

import java.time.LocalDate;
import java.util.List;

public class PacienteDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String numeroIdentificacion;
    private LocalDate fechaNacimiento;
    private String telefono;
    private String direccion;

    // Para RESPUESTA: lista simple (id, nombre)
    private List<OptionDTO> alergias;

    // Para ENTRADA (create/update): IDs de alergia seleccionados
    private List<Long> alergiaIds;

    // ===== Getters/Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getNumeroIdentificacion() { return numeroIdentificacion; }
    public void setNumeroIdentificacion(String numeroIdentificacion) { this.numeroIdentificacion = numeroIdentificacion; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public List<OptionDTO> getAlergias() { return alergias; }
    public void setAlergias(List<OptionDTO> alergias) { this.alergias = alergias; }

    public List<Long> getAlergiaIds() { return alergiaIds; }
    public void setAlergiaIds(List<Long> alergiaIds) { this.alergiaIds = alergiaIds; }
}
