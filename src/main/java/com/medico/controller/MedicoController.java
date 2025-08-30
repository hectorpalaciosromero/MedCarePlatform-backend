package com.medico.controller;

import com.medico.model.Medico;
import com.medico.security.UserUtils;
import com.medico.service.MedicoService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    private final MedicoService medicoService;
    private final UserUtils userUtils;

    public MedicoController(MedicoService medicoService, UserUtils userUtils) {
        this.medicoService = medicoService;
        this.userUtils = userUtils;
    }

    // ---------- LISTA ----------
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public List<Medico> getAllMedicos() {
        return medicoService.findAll();
    }

    // ---------- OBTENER POR ID ----------
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO') or hasRole('PACIENTE')")
    public ResponseEntity<Medico> getMedicoById(@PathVariable Long id) {
        Optional<Medico> medico = medicoService.findById(id);
        return medico.map(ResponseEntity::ok)
                     .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ---------- VALIDACIÓN DE LICENCIA ÚNICA ----------
    // GET /api/medicos/exists-licencia?numero=ABC123&id=45   (id opcional para excluirse)
    @GetMapping(value = "/exists-licencia", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> existsLicencia(
            @RequestParam("numero") String numero,
            @RequestParam(value = "id", required = false) Long id
    ) {
        if (numero == null || numero.trim().isEmpty()) {
            return ResponseEntity.ok(false);
        }
        final String normalized = numero.trim();

        boolean exists = (id == null)
                ? medicoService.existsByNumeroLicencia(normalized)
                : medicoService.existsByNumeroLicenciaAndIdNot(normalized, id);

        return ResponseEntity.ok(exists);
    }

    // ---------- CREAR (con usuario/contraseña opcional en el payload) ----------
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createMedico(@RequestBody Medico medico) {
        try {
            // El servicio valida licencia y, si viene medico.usuario.{username,password},
            // crea el User con ROLE_MEDICO y lo vincula.
            Medico nuevoMedico = medicoService.saveWithAccount(medico);
            return ResponseEntity.ok(nuevoMedico);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(500).body("Error interno al crear el médico");
        }
    }

    // ---------- ACTUALIZAR ----------
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('MEDICO')")
    public ResponseEntity<?> updateMedico(@PathVariable Long id, @RequestBody Medico medicoDetails) {
        Optional<Medico> medicoOpt = medicoService.findById(id);
        if (medicoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Medico medico = medicoOpt.get();

        // Si cambia licencia, valida duplicado excluyéndose a sí mismo
        if (medicoDetails.getNumeroLicencia() != null) {
            String lic = medicoDetails.getNumeroLicencia().trim();
            if (lic.isEmpty()) {
                return ResponseEntity.badRequest().body("El número de licencia es obligatorio");
            }
            if (medicoService.existsByNumeroLicenciaAndIdNot(lic, id)) {
                return ResponseEntity.badRequest().body("El número de licencia ya está registrado");
            }
            medico.setNumeroLicencia(lic);
        }

        // Resto de campos (no tocamos credenciales aquí)
        if (medicoDetails.getNombre() != null) medico.setNombre(medicoDetails.getNombre());
        if (medicoDetails.getApellido() != null) medico.setApellido(medicoDetails.getApellido());
        if (medicoDetails.getTelefono() != null) medico.setTelefono(medicoDetails.getTelefono());
        if (medicoDetails.getEmail() != null) medico.setEmail(medicoDetails.getEmail());
        if (medicoDetails.getEspecialidad() != null) medico.setEspecialidad(medicoDetails.getEspecialidad());
        if (medicoDetails.getEstado() != null) medico.setEstado(medicoDetails.getEstado());
        if (medicoDetails.getDisponible() != null) medico.setDisponible(medicoDetails.getDisponible());
        if (medicoDetails.getTarifaConsulta() != null) medico.setTarifaConsulta(medicoDetails.getTarifaConsulta());

        Medico updatedMedico = medicoService.save(medico);
        return ResponseEntity.ok(updatedMedico);
    }

    // ---------- ELIMINAR ----------
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteMedico(@PathVariable Long id) {
        if (!medicoService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        medicoService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // ---------- POR ESPECIALIDAD ----------
    @GetMapping(value = "/especialidad/{especialidad}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('PACIENTE')")
    public List<Medico> getMedicosByEspecialidad(@PathVariable String especialidad) {
        return medicoService.findByEspecialidad(especialidad);
    }

    // ---------- PERFIL DEL MÉDICO LOGUEADO ----------
    @GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('MEDICO')")
    public ResponseEntity<Medico> getCurrentMedico() {
        Long userId = userUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        Optional<Medico> medico = medicoService.findByUsuarioId(userId);
        return medico.map(ResponseEntity::ok)
                     .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
