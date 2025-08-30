package com.medico.controller;

import com.medico.dto.OptionDTO;
import com.medico.dto.PacienteDTO;
import com.medico.model.Alergia;
import com.medico.model.Paciente;
import com.medico.repository.AlergiaRepository;
import com.medico.service.PacienteService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;
    private final AlergiaRepository alergiaRepo;

    public PacienteController(PacienteService pacienteService, AlergiaRepository alergiaRepo) {
        this.pacienteService = pacienteService;
        this.alergiaRepo = alergiaRepo;
    }

    // ======= LISTAR =======
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PacienteDTO> getAllPacientes() {
        return pacienteService.findAll().stream().map(this::toDTO).toList();
    }

    // ======= OBTENER =======
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public PacienteDTO getById(@PathVariable Long id) {
        Paciente p = pacienteService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
        return toDTO(p);
    }

    // ======= CREAR =======
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PacienteDTO> create(@RequestBody PacienteDTO dto) {
        Paciente entity = fromDTO(dto, new Paciente());
        Paciente saved = pacienteService.save(entity);
        return ResponseEntity.created(URI.create("/api/pacientes/" + saved.getId())).body(toDTO(saved));
    }

    // ======= ACTUALIZAR =======
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public PacienteDTO update(@PathVariable Long id, @RequestBody PacienteDTO dto) {
        Paciente db = pacienteService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
        Paciente updated = fromDTO(dto, db);
        return toDTO(pacienteService.save(updated));
    }

    // ======= ELIMINAR =======
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // Usa tu borrado en cascada; no eliminamos usuarios vinculados
        pacienteService.deleteCascade(id, false);
        return ResponseEntity.noContent().build();
    }

    // ================== MAPEOS ==================

    private PacienteDTO toDTO(Paciente p) {
        PacienteDTO dto = new PacienteDTO();
        dto.setId(p.getId());
        dto.setNombre(p.getNombre());
        dto.setApellido(p.getApellido());
        dto.setNumeroIdentificacion(p.getNumeroIdentificacion());
        dto.setFechaNacimiento(p.getFechaNacimiento());
        dto.setTelefono(p.getTelefono());
        dto.setDireccion(p.getDireccion());

        // alergias -> OptionDTO (para mostrar en el front)
        dto.setAlergias(
            p.getAlergias().stream()
                .map(a -> new OptionDTO(a.getId(), a.getNombre()))
                .toList()
        );

        // también devolvemos los IDs seleccionados (útil para precargar el multiselect)
        dto.setAlergiaIds(
            p.getAlergias().stream().map(Alergia::getId).toList()
        );

        return dto;
    }

    private Paciente fromDTO(PacienteDTO dto, Paciente p) {
        p.setNombre(dto.getNombre());
        p.setApellido(dto.getApellido());
        p.setNumeroIdentificacion(dto.getNumeroIdentificacion());
        p.setFechaNacimiento(dto.getFechaNacimiento());
        p.setTelefono(dto.getTelefono());
        p.setDireccion(dto.getDireccion());

        // Mapear IDs -> entidades
        p.getAlergias().clear();
        if (dto.getAlergiaIds() != null && !dto.getAlergiaIds().isEmpty()) {
            List<Alergia> alergias = alergiaRepo.findAllById(dto.getAlergiaIds());
            p.setAlergias(new HashSet<>(alergias));
        }
        return p;
    }
}
