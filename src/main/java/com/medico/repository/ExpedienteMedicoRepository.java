package com.medico.repository;

import com.medico.model.ExpedienteMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExpedienteMedicoRepository extends JpaRepository<ExpedienteMedico, Long> {
    Optional<ExpedienteMedico> findByPacienteId(Long pacienteId);
    boolean existsByPacienteId(Long pacienteId);
}
