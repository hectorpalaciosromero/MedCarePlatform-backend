package com.medico.service;

import com.medico.model.Alergia;
import com.medico.repository.AlergiaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AlergiaService {
    private final AlergiaRepository repo;
    public AlergiaService(AlergiaRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<Alergia> findAll() { return repo.findAll(); }

    @Transactional(readOnly = true)
    public Alergia findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Alergia no encontrada"));
    }

    @Transactional
    public Alergia create(Alergia a) {
        if (a.getNombre() == null || a.getNombre().isBlank())
            throw new IllegalArgumentException("El nombre es requerido");
        if (repo.existsByNombreIgnoreCase(a.getNombre()))
            throw new IllegalArgumentException("Ya existe una alergia con ese nombre");
        return repo.save(a);
    }

    @Transactional
    public Alergia update(Long id, Alergia payload) {
        Alergia db = findById(id);
        if (payload.getNombre() == null || payload.getNombre().isBlank())
            throw new IllegalArgumentException("El nombre es requerido");
        if (!db.getNombre().equalsIgnoreCase(payload.getNombre())
                && repo.existsByNombreIgnoreCase(payload.getNombre())) {
            throw new IllegalArgumentException("Ya existe una alergia con ese nombre");
        }
        db.setNombre(payload.getNombre().trim());
        db.setDescripcion(payload.getDescripcion());
        return repo.save(db);
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new IllegalArgumentException("Alergia no encontrada");
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Alergia> findByPacienteId(Long pacienteId) {
        return repo.findAllByPacienteId(pacienteId);
    }
}
