package com.medico.repository;

import com.medico.model.DiaSemana;
import com.medico.model.HorarioAtencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HorarioAtencionRepository extends JpaRepository<HorarioAtencion, Long> {
	void deleteByMedicoId(Long medicoId);
	  List<HorarioAtencion> findByMedicoIdAndDia(Long medicoId, DiaSemana dia);
	  List<HorarioAtencion> findByMedicoId(Long medicoId);

}