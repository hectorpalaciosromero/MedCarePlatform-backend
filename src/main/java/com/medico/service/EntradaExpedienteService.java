package com.medico.service;

import com.medico.dto.EntradaExpedienteDTO;
import com.medico.model.EntradaExpediente;
import com.medico.model.ExpedienteMedico;
import com.medico.model.Medico;
import com.medico.repository.EntradaExpedienteRepository;
import com.medico.repository.ExpedienteMedicoRepository;
import com.medico.repository.MedicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class EntradaExpedienteService {

    private final EntradaExpedienteRepository entradaRepo;
    private final ExpedienteMedicoRepository expedienteRepo;
    private final MedicoRepository medicoRepo;

    public EntradaExpedienteService(EntradaExpedienteRepository entradaRepo,
                                    ExpedienteMedicoRepository expedienteRepo,
                                    MedicoRepository medicoRepo) {
        this.entradaRepo = entradaRepo;
        this.expedienteRepo = expedienteRepo;
        this.medicoRepo = medicoRepo;
    }

    /* ---------- Helpers de mapeo ---------- */

    private EntradaExpedienteDTO toDTO(EntradaExpediente e) {
        EntradaExpedienteDTO d = new EntradaExpedienteDTO();
        d.setId(e.getId());
        d.setExpedienteId(e.getExpediente() != null ? e.getExpediente().getId() : null);
        d.setMedicoId(e.getMedico() != null ? e.getMedico().getId() : null);
        d.setFecha(e.getFecha() != null ? e.getFecha().toString() : null);
        d.setTipo(e.getTipo());
        d.setTitulo(e.getTitulo());
        d.setDescripcion(e.getDescripcion());
        d.setNotas(e.getNotas());
        return d;
    }

    private void applyDTO(EntradaExpediente entity, EntradaExpedienteDTO dto) {
        if (dto.getExpedienteId() != null) {
            ExpedienteMedico ex = expedienteRepo.findById(dto.getExpedienteId())
                    .orElseThrow(() -> new NoSuchElementException("Expediente no encontrado: " + dto.getExpedienteId()));
            entity.setExpediente(ex);
        }
        if (dto.getMedicoId() != null) {
            Medico m = medicoRepo.findById(dto.getMedicoId())
                    .orElseThrow(() -> new NoSuchElementException("Medico no encontrado: " + dto.getMedicoId()));
            entity.setMedico(m);
        }
        if (dto.getFecha() != null) {
            try {
                entity.setFecha(LocalDateTime.parse(dto.getFecha()));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Formato de fecha inválido (use ISO-8601): " + dto.getFecha());
            }
        }
        if (dto.getTipo() != null) entity.setTipo(dto.getTipo());
        if (dto.getTitulo() != null) entity.setTitulo(dto.getTitulo());
        if (dto.getDescripcion() != null) entity.setDescripcion(dto.getDescripcion());
        if (dto.getNotas() != null) entity.setNotas(dto.getNotas());
    }

    /* ---------- Consultas ---------- */

    public Optional<EntradaExpedienteDTO> findById(Long id) {
        return entradaRepo.findById(id).map(this::toDTO);
    }

    public List<EntradaExpedienteDTO> findByExpediente(Long expedienteId) {
        return entradaRepo.findByExpedienteId(expedienteId).stream().map(this::toDTO).toList();
    }

    public List<EntradaExpedienteDTO> findByPaciente(Long pacienteId) {
        return entradaRepo.findByExpedientePacienteId(pacienteId).stream().map(this::toDTO).toList();
    }

    /* ---------- Comandos ---------- */

    @Transactional
    public EntradaExpedienteDTO create(EntradaExpedienteDTO dto) {
        EntradaExpediente e = new EntradaExpediente();
        applyDTO(e, dto);
        // si no vino fecha, setear ahora
        if (e.getFecha() == null) e.setFecha(LocalDateTime.now());
        e = entradaRepo.save(e);
        return toDTO(e);
    }

    @Transactional
    public Optional<EntradaExpedienteDTO> update(Long id, EntradaExpedienteDTO dto) {
        return entradaRepo.findById(id).map(e -> {
            applyDTO(e, dto);
            return toDTO(entradaRepo.save(e));
        });
    }

    @Transactional
    public void delete(Long id) {
        entradaRepo.deleteById(id);
    }

    @Transactional
    public void deleteByExpediente(Long expedienteId) {
        entradaRepo.deleteByExpedienteId(expedienteId);
    }
}
