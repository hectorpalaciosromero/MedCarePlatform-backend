package com.medico.repository;

import com.medico.dto.CitaDTO;
import com.medico.model.Cita;
import com.medico.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

  List<Cita> findByPacienteId(Long pacienteId);
  List<Cita> findByMedicoId(Long medicoId);
  List<Cita> findByMedicoIdAndFecha(Long medicoId, LocalDate fecha);

  boolean existsByMedicoIdAndFechaAndHora(Long medicoId, LocalDate fecha, LocalTime hora);

  @Query("""
     select (count(c) > 0)
     from Cita c
     where c.medico.id = :medicoId and c.fecha = :fecha and c.hora = :hora and c.id <> :id
  """)
  boolean existsByMedicoIdAndFechaAndHoraAndIdNot(@Param("medicoId") Long medicoId,
                                                  @Param("fecha") LocalDate fecha,
                                                  @Param("hora") LocalTime hora,
                                                  @Param("id") Long id);

  List<Cita> findByPacienteIdAndFecha(Long pacienteId, LocalDate fecha);
  long countByPacienteIdAndFecha(Long pacienteId, LocalDate fecha);

  void deleteByPacienteId(Long pacienteId);

  @Query("SELECT COUNT(c) FROM Cita c WHERE c.fecha = :fecha")
  long countByFecha(@Param("fecha") LocalDate fecha);

  @Query("SELECT COUNT(c) FROM Cita c WHERE c.estado = :estado AND c.fecha BETWEEN :start AND :end")
  long countByEstadoAndFechaBetween(@Param("estado") EstadoCita estado,
                                    @Param("start") LocalDate start,
                                    @Param("end") LocalDate end);

  @Query("""
    select new com.medico.dto.CitaDTO(
      c.id, c.fecha, c.hora,
      p.id, concat(p.nombre, ' ', coalesce(p.apellido, '')),
      m.id, concat(m.nombre, ' ', coalesce(m.apellido, '')),
      CONCAT('', c.estado), c.motivo, c.tarifaAplicada
    )
    from Cita c
    join c.paciente p
    join c.medico m
    order by c.fecha desc, c.hora desc
  """)
  List<CitaDTO> findAllAsDto();
}
