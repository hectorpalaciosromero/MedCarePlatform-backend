package com.medico.service;

import com.medico.dto.ExpedienteDTO;
import com.medico.model.ExpedienteMedico;
import com.medico.model.EntradaExpediente;
import com.medico.model.Paciente;
import com.medico.repository.EntradaExpedienteRepository;
import com.medico.repository.ExpedienteMedicoRepository;
import com.medico.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class ExpedienteService {

    private final ExpedienteMedicoRepository expedienteRepository;
    private final EntradaExpedienteRepository entradaRepository;
    private final PacienteRepository pacienteRepository;

    public ExpedienteService(ExpedienteMedicoRepository expedienteRepository,
                             EntradaExpedienteRepository entradaRepository,
                             PacienteRepository pacienteRepository) {
        this.expedienteRepository = expedienteRepository;
        this.entradaRepository = entradaRepository;
        this.pacienteRepository = pacienteRepository;
    }

    // ===== CRUD Expediente =====

    public List<ExpedienteMedico> findAll() {
        return expedienteRepository.findAll();
    }

    public Optional<ExpedienteMedico> findById(Long id) {
        return expedienteRepository.findById(id);
    }

    public Optional<ExpedienteMedico> findByPacienteId(Long pacienteId) {
        return expedienteRepository.findByPacienteId(pacienteId);
    }

    public boolean existsByPacienteId(Long pacienteId) {
        return expedienteRepository.existsByPacienteId(pacienteId);
    }

    @Transactional
    public ExpedienteMedico createFromDTO(ExpedienteDTO dto) {
        if (dto.getPacienteId() == null) {
            throw new IllegalArgumentException("pacienteId es requerido");
        }
        if (expedienteRepository.existsByPacienteId(dto.getPacienteId())) {
            throw new IllegalStateException("Ya existe un expediente para el paciente " + dto.getPacienteId());
        }

        Paciente p = pacienteRepository.findById(dto.getPacienteId())
                .orElseThrow(() -> new NoSuchElementException("Paciente no encontrado: " + dto.getPacienteId()));

        ExpedienteMedico e = new ExpedienteMedico();
        e.setPaciente(p);
        e.setTipoSangre(dto.getTipoSangre());
        e.setAltura(dto.getAltura());
        e.setPeso(dto.getPeso());
        e.setCondicionesCronicas(dto.getCondicionesCronicas());

        return expedienteRepository.save(e);
    }

    @Transactional
    public Optional<ExpedienteMedico> updateFromDTO(Long id, ExpedienteDTO dto) {
        return expedienteRepository.findById(id).map(e -> {
            if (dto.getPacienteId() != null && !dto.getPacienteId().equals(
                    e.getPaciente() != null ? e.getPaciente().getId() : null)) {
                Paciente p = pacienteRepository.findById(dto.getPacienteId())
                        .orElseThrow(() -> new NoSuchElementException("Paciente no encontrado: " + dto.getPacienteId()));
                e.setPaciente(p);
            }
            if (dto.getTipoSangre() != null) e.setTipoSangre(dto.getTipoSangre());
            if (dto.getAltura() != null) e.setAltura(dto.getAltura());
            if (dto.getPeso() != null) e.setPeso(dto.getPeso());
            if (dto.getCondicionesCronicas() != null) e.setCondicionesCronicas(dto.getCondicionesCronicas());

            return expedienteRepository.save(e);
        });
    }

    @Transactional
    public void deleteExpediente(Long id) {
        expedienteRepository.deleteById(id);
    }

    // ===== Entradas =====

    public List<EntradaExpediente> findEntradasByExpedienteId(Long expedienteId) {
        return entradaRepository.findByExpedienteId(expedienteId);
    }

    public List<EntradaExpediente> findEntradasByPacienteId(Long pacienteId) {
        return entradaRepository.findByExpedientePacienteId(pacienteId);
    }

    public Optional<EntradaExpediente> findEntradaById(Long id) {
        return entradaRepository.findById(id);
    }

    @Transactional
    public EntradaExpediente saveEntrada(EntradaExpediente entrada) {
        return entradaRepository.save(entrada);
    }

    @Transactional
    public void deleteEntrada(Long id) {
        entradaRepository.deleteById(id);
    }
}
