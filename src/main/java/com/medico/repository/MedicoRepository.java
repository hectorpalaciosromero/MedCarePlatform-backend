package com.medico.repository;

import com.medico.model.Medico;
import com.medico.model.Especialidad;
import com.medico.model.EstadoDoctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicoRepository extends JpaRepository<Medico, Long> {
    List<Medico> findByEspecialidad(Especialidad especialidad);
    List<Medico> findByEstado(EstadoDoctor estado);
    List<Medico> findByDisponible(Boolean disponible);
    boolean existsByNumeroLicencia(String numeroLicencia);
    Optional<Medico> findByNumeroLicencia(String numeroLicencia);
    Optional<Medico> findByUsuario_Id(Long userId);
    boolean existsByNumeroLicenciaAndIdNot(String numero, Long id);
}
