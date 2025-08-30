package com.medico.controller;

import com.medico.dto.ExpedienteDTO;
import com.medico.model.ExpedienteMedico;
import com.medico.security.UserUtils;
import com.medico.service.ExpedienteService;
import com.medico.service.PacienteService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/expedientes")
public class ExpedienteController {

    private final ExpedienteService expedienteService;
    private final PacienteService pacienteService;
    private final UserUtils userUtils;

    public ExpedienteController(ExpedienteService expedienteService,
                                PacienteService pacienteService,
                                UserUtils userUtils) {
        this.expedienteService = expedienteService;
        this.pacienteService = pacienteService;
        this.userUtils = userUtils;
    }

    // ========== util mapeo ==========
    private ExpedienteDTO toDTO(ExpedienteMedico e) {
        String nombre =
            (e.getPaciente() != null && e.getPaciente().getNombre() != null)
                ? e.getPaciente().getNombre()
                : e.getPaciente() != null
                    ? String.valueOf(e.getPaciente().getId())
                    : null;

        return new ExpedienteDTO(
                e.getId(),
                e.getPaciente() != null ? e.getPaciente().getId() : null,
                nombre,
                e.getTipoSangre(),
                e.getAltura(),
                e.getPeso(),
                e.getCondicionesCronicas()
        );
    }

    // ========== CRUD Expediente ==========

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public List<ExpedienteDTO> getAllExpedientes() {
        return expedienteService.findAll().stream().map(this::toDTO).toList();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<ExpedienteDTO> getExpedienteById(@PathVariable Long id) {
        return expedienteService.findById(id)
                .map(e -> ResponseEntity.ok(toDTO(e)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/paciente/{pacienteId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO') or hasRole('PACIENTE')")
    public ResponseEntity<ExpedienteDTO> getExpedienteByPacienteId(@PathVariable Long pacienteId) {
        Long currentUserId = userUtils.getCurrentUserId();

        boolean hasAccess = false;
        var paciente = pacienteService.findByUsuarioId(currentUserId);

        if (paciente.isPresent() && paciente.get().getId().equals(pacienteId)) {
            hasAccess = true; 
        } else {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            hasAccess = auth.getAuthorities().stream().anyMatch(a ->
                    "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_MEDICO".equals(a.getAuthority()));
        }

        if (!hasAccess) return ResponseEntity.status(403).build();

        return expedienteService.findByPacienteId(pacienteId)
                .map(e -> ResponseEntity.ok(toDTO(e)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PACIENTE')")
    public ResponseEntity<ExpedienteDTO> getCurrentUserExpediente() {
        Long userId = userUtils.getCurrentUserId();
        if (userId == null) return ResponseEntity.status(401).build();

        var paciente = pacienteService.findByUsuarioId(userId);
        if (paciente.isEmpty()) return ResponseEntity.notFound().build();

        return expedienteService.findByPacienteId(paciente.get().getId())
                .map(e -> ResponseEntity.ok(toDTO(e)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<ExpedienteDTO> createExpediente(@RequestBody ExpedienteDTO in) {
        var saved = expedienteService.createFromDTO(in);
        return ResponseEntity.ok(toDTO(saved));
    }

    @PutMapping(value="/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<ExpedienteDTO> updateExpediente(@PathVariable Long id, @RequestBody ExpedienteDTO in) {
        return expedienteService.updateFromDTO(id, in)
                .map(e -> ResponseEntity.ok(toDTO(e)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<Void> deleteExpediente(@PathVariable Long id) {
        if (expedienteService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        expedienteService.deleteExpediente(id);
        return ResponseEntity.noContent().build();
    }

}
