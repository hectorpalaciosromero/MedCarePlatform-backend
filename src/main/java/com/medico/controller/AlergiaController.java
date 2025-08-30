package com.medico.controller;

import com.medico.dto.OptionDTO;
import com.medico.model.Alergia;
import com.medico.service.AlergiaService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping(value = "/api/alergias", produces = MediaType.APPLICATION_JSON_VALUE)
public class AlergiaController {

    private final AlergiaService service;
    public AlergiaController(AlergiaService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<List<Alergia>> findAll(
            @RequestParam(value = "pacienteId", required = false) Long pacienteId) {
        List<Alergia> out = (pacienteId != null)
                ? service.findByPacienteId(pacienteId)
                : service.findAll();
        return ResponseEntity.ok(out);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Alergia> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Alergia> create(@RequestBody Alergia payload) {
        Alergia created = service.create(payload);
        return ResponseEntity.created(URI.create("/api/alergias/" + created.getId())).body(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Alergia> update(@PathVariable Long id, @RequestBody Alergia payload) {
        return ResponseEntity.ok(service.update(id, payload));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/options")
    public ResponseEntity<List<OptionDTO>> options() {
        List<OptionDTO> out = service.findAll().stream()
                .map(a -> new OptionDTO(a.getId(), a.getNombre()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(out);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }
}
