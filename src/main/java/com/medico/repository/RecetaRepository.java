package com.medico.repository;

import com.medico.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecetaRepository extends JpaRepository<Receta, Long> {
    List<Receta> findByPacienteId(Long pacienteId);
    List<Receta> findByMedicoId(Long medicoId);
    
    @Query("SELECT COUNT(r) FROM Receta r WHERE r.fechaEmision BETWEEN :start AND :end")
    long countByFechaEmisionBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
    void deleteByPacienteId(Long pacienteId);

}