package com.medico.service;

import com.medico.dto.ItemRecetaDTO;
import com.medico.dto.RecetaDTO;
import com.medico.model.ItemReceta;
import com.medico.model.Medicamento;
import com.medico.model.Medico;
import com.medico.model.Paciente;
import com.medico.model.Receta;
import com.medico.repository.ItemRecetaRepository;
import com.medico.repository.MedicamentoRepository;
import com.medico.repository.MedicoRepository;
import com.medico.repository.PacienteRepository;
import com.medico.repository.RecetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final MedicamentoRepository medicamentoRepository;
    private final ItemRecetaRepository itemRecetaRepository;

    public RecetaService(RecetaRepository recetaRepository,
                         PacienteRepository pacienteRepository,
                         MedicoRepository medicoRepository,
                         MedicamentoRepository medicamentoRepository,
                         ItemRecetaRepository itemRecetaRepository) {
        this.recetaRepository = recetaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.medicamentoRepository = medicamentoRepository;
        this.itemRecetaRepository = itemRecetaRepository;
    }

    public List<Receta> findAll() {
        return recetaRepository.findAll();
    }

    public Optional<Receta> findById(Long id) {
        return recetaRepository.findById(id);
    }

    public boolean existsById(Long id) {
        return recetaRepository.existsById(id);
    }

    /** Conteo de recetas del mes actual */
    public long contarRecetasEsteMes() {
        YearMonth ym = YearMonth.now();
        LocalDate inicio = ym.atDay(1);
        LocalDate fin = ym.atEndOfMonth();
        return recetaRepository.countByFechaEmisionBetween(inicio, fin);
    }

    /** Crear receta desde DTO (incluye indicaciones/observaciones e items) */
    @Transactional
    public Receta createFromDTO(RecetaDTO dto) {
        Receta r = new Receta();

        Paciente p = pacienteRepository.findById(dto.getPacienteId())
                .orElseThrow(() -> new NoSuchElementException("Paciente no encontrado: " + dto.getPacienteId()));
        Medico m = medicoRepository.findById(dto.getMedicoId())
                .orElseThrow(() -> new NoSuchElementException("Médico no encontrado: " + dto.getMedicoId()));

        r.setPaciente(p);
        r.setMedico(m);
        r.setFechaEmision(dto.getFechaEmision());
        r.setFechaCaducidad(dto.getFechaCaducidad());
        r.setIndicaciones(dto.getIndicaciones());
        r.setObservaciones(dto.getObservaciones());

        // Guardar primero la receta para obtener ID
        r = recetaRepository.save(r);

        // Ítems
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (ItemRecetaDTO it : dto.getItems()) {
                Medicamento med = medicamentoRepository.findById(it.getMedicamentoId())
                        .orElseThrow(() -> new NoSuchElementException("Medicamento no encontrado: " + it.getMedicamentoId()));

                ItemReceta ir = new ItemReceta();
                ir.setReceta(r);
                ir.setMedicamento(med);
                ir.setDosis(it.getDosis());
                ir.setFrecuencia(it.getFrecuencia());

                itemRecetaRepository.save(ir);
            }
        }

        return r;
    }
    
    @Transactional
    public void deleteById(Long id) {
        itemRecetaRepository.deleteByRecetaId(id); 
        recetaRepository.deleteById(id);           
    }

    @Transactional
    public Optional<Receta> updateFromDTO(Long id, RecetaDTO dto) {
        return recetaRepository.findById(id).map(r -> {
            if (dto.getPacienteId() != null) {
                Paciente p = pacienteRepository.findById(dto.getPacienteId())
                        .orElseThrow(() -> new NoSuchElementException("Paciente no encontrado: " + dto.getPacienteId()));
                r.setPaciente(p);
            }
            if (dto.getMedicoId() != null) {
                Medico m = medicoRepository.findById(dto.getMedicoId())
                        .orElseThrow(() -> new NoSuchElementException("Médico no encontrado: " + dto.getMedicoId()));
                r.setMedico(m);
            }

            if (dto.getFechaEmision() != null)   r.setFechaEmision(dto.getFechaEmision());
            if (dto.getFechaCaducidad() != null) r.setFechaCaducidad(dto.getFechaCaducidad());
            if (dto.getIndicaciones() != null)   r.setIndicaciones(dto.getIndicaciones());
            if (dto.getObservaciones() != null)  r.setObservaciones(dto.getObservaciones());

            // Reemplazar items si el DTO los envía
            if (dto.getItems() != null) {
                // borrar actuales
                List<ItemReceta> actuales = new ArrayList<>(r.getItems() == null ? List.of() : r.getItems());
                if (!actuales.isEmpty()) {
                    itemRecetaRepository.deleteAll(actuales);
                    r.getItems().clear();
                }
                // crear nuevos
                for (ItemRecetaDTO it : dto.getItems()) {
                    Medicamento med = medicamentoRepository.findById(it.getMedicamentoId())
                            .orElseThrow(() -> new NoSuchElementException("Medicamento no encontrado: " + it.getMedicamentoId()));

                    ItemReceta ir = new ItemReceta();
                    ir.setReceta(r);
                    ir.setMedicamento(med);
                    ir.setDosis(it.getDosis());
                    ir.setFrecuencia(it.getFrecuencia());
                    itemRecetaRepository.save(ir);
                }
            }

            return recetaRepository.save(r);
        });
    }
}
