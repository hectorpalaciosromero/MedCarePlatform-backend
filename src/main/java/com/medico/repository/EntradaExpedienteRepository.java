package com.medico.repository;

import com.medico.model.EntradaExpediente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntradaExpedienteRepository extends JpaRepository<EntradaExpediente, Long> {
    List<EntradaExpediente> findByExpedienteId(Long expedienteId);
    List<EntradaExpediente> findByExpedientePacienteId(Long pacienteId);
    List<EntradaExpediente> findByMedicoId(Long medicoId);
    void deleteByExpedienteId(Long expedienteId);
}