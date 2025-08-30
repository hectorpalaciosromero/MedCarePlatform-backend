package com.medico.controller;

import com.medico.dto.ItemRecetaDTO;
import com.medico.dto.RecetaDTO;
import com.medico.model.Receta;
import com.medico.service.RecetaService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/recetas")
public class RecetaController {

    private final RecetaService recetaService;

    public RecetaController(RecetaService recetaService) {
        this.recetaService = recetaService;
    }

    private RecetaDTO toDTO(Receta r) {
        RecetaDTO dto = new RecetaDTO();
        dto.setId(r.getId());
        dto.setPacienteId(r.getPaciente().getId());
        dto.setMedicoId(r.getMedico().getId());
        dto.setFechaEmision(r.getFechaEmision());
        dto.setFechaCaducidad(r.getFechaCaducidad());
        dto.setIndicaciones(r.getIndicaciones());
        dto.setObservaciones(r.getObservaciones());

        if (r.getItems() != null) {
            dto.setItems(r.getItems().stream().map(it -> {
                ItemRecetaDTO d = new ItemRecetaDTO();
                d.setMedicamentoId(it.getMedicamento().getId());
                d.setDosis(it.getDosis());
                d.setFrecuencia(it.getFrecuencia());
                return d;
            }).toList());
        }
        return dto;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public List<RecetaDTO> list() {
        return recetaService.findAll().stream().map(this::toDTO).toList();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<RecetaDTO> get(@PathVariable Long id) {
        return recetaService.findById(id)
                .map(r -> ResponseEntity.ok(toDTO(r)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<RecetaDTO> create(@RequestBody RecetaDTO in) {
        Receta saved = recetaService.createFromDTO(in);
        return ResponseEntity.ok(toDTO(saved));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<RecetaDTO> update(@PathVariable Long id, @RequestBody RecetaDTO in) {
        return recetaService.updateFromDTO(id, in)
                .map(r -> ResponseEntity.ok(toDTO(r)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!recetaService.existsById(id)) return ResponseEntity.notFound().build();
        recetaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estadisticas/mes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<Long> contarMes() {
        return ResponseEntity.ok(recetaService.contarRecetasEsteMes());
    }
}
