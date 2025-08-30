package com.medico.controller;

import com.medico.dto.EntradaExpedienteDTO;
import com.medico.service.EntradaExpedienteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping // sin prefijo aquí, usamos rutas absolutas en los métodos
public class EntradaExpedienteController {

    private final EntradaExpedienteService service;

    public EntradaExpedienteController(EntradaExpedienteService service) {
        this.service = service;
    }

    /* ===== CRUD plano: /api/entradas ===== */

    @GetMapping("/api/entradas/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<EntradaExpedienteDTO> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/api/entradas")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<EntradaExpedienteDTO> create(@RequestBody EntradaExpedienteDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/api/entradas/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<EntradaExpedienteDTO> update(@PathVariable Long id,
                                                       @RequestBody EntradaExpedienteDTO dto) {
        return service.update(id, dto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/api/entradas/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /* ===== Rutas anidadas bajo /api/expedientes/{expedienteId} ===== */

    @GetMapping("/api/expedientes/{expedienteId}/entradas")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public List<EntradaExpedienteDTO> listByExpediente(@PathVariable Long expedienteId) {
        return service.findByExpediente(expedienteId);
    }

    @PostMapping("/api/expedientes/{expedienteId}/entradas")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<EntradaExpedienteDTO> createInExpediente(@PathVariable Long expedienteId,
                                                                   @RequestBody EntradaExpedienteDTO dto) {
        dto.setExpedienteId(expedienteId);
        return ResponseEntity.ok(service.create(dto));
    }

    @DeleteMapping("/api/expedientes/{expedienteId}/entradas")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<Void> deleteAllInExpediente(@PathVariable Long expedienteId) {
        service.deleteByExpediente(expedienteId);
        return ResponseEntity.noContent().build();
    }
}
