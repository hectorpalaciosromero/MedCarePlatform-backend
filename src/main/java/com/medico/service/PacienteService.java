package com.medico.service;

import com.medico.model.Paciente;
import com.medico.model.User;
import com.medico.repository.CitaRepository;
import com.medico.repository.EntradaExpedienteRepository;
import com.medico.repository.ExpedienteMedicoRepository;
import com.medico.repository.PacienteRepository;
import com.medico.repository.RecetaRepository;
import com.medico.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PacienteService {

    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private UserRepository userRepository;

    @Autowired private ExpedienteMedicoRepository expedienteRepository;
    @Autowired private EntradaExpedienteRepository entradaExpedienteRepository;

    @Autowired private CitaRepository citaRepository;
    @Autowired private RecetaRepository recetaRepository;

    // -------- Métodos usados por el controller --------
    public List<Paciente> findAll() { return pacienteRepository.findAll(); }

    public Optional<Paciente> findById(Long id) { return pacienteRepository.findById(id); }

    public Optional<Paciente> findByUsuarioId(Long userId) { return pacienteRepository.findByUsuarioId(userId); }

    public Paciente save(Paciente p) { return pacienteRepository.save(p); }

    public boolean existsById(Long id) { return pacienteRepository.existsById(id); }

    public long contarPacientes() { return pacienteRepository.count(); }

    // -------- BORRADO EN CASCADA (buscar y eliminar) --------
    @Transactional
    public void deleteCascade(Long pacienteId, boolean deleteUsersToo) {
        // 0) Validación
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no existe: " + pacienteId));

        // 1) Hijos directos (se cargan y se borran)
        var recetas = recetaRepository.findByPacienteId(pacienteId);
        if (!recetas.isEmpty()) {
            recetaRepository.deleteAll(recetas);
        }

        var citas = citaRepository.findByPacienteId(pacienteId);
        if (!citas.isEmpty()) {
            citaRepository.deleteAll(citas);
        }

        // 2) Expediente y sus entradas
        expedienteRepository.findByPacienteId(pacienteId).ifPresent(exp -> {
            var entradas = entradaExpedienteRepository.findByExpedienteId(exp.getId());
            if (!entradas.isEmpty()) {
                entradaExpedienteRepository.deleteAll(entradas);
            }
            expedienteRepository.deleteById(exp.getId());
        });

        // 3) Usuarios vinculados al paciente
        var usuarios = userRepository.findByPacienteId(pacienteId);
        if (deleteUsersToo) {
            if (!usuarios.isEmpty()) {
                userRepository.deleteAll(usuarios);
            }
        } else {
            for (User u : usuarios) {
                u.setPaciente(null);
            }
            if (!usuarios.isEmpty()) {
                userRepository.saveAll(usuarios);
            }
        }

        // 4) Finalmente, borrar el Paciente
        pacienteRepository.deleteById(pacienteId);
    }
}
