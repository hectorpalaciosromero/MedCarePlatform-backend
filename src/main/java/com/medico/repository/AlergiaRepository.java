package com.medico.repository;

import com.medico.model.Alergia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AlergiaRepository extends JpaRepository<Alergia, Long> {
    boolean existsByNombreIgnoreCase(String nombre);

    @Query("""
           SELECT a
           FROM Paciente p
           JOIN p.alergias a
           WHERE p.id = :pacienteId
           """)
    List<Alergia> findAllByPacienteId(@Param("pacienteId") Long pacienteId);
}
