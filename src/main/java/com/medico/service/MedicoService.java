package com.medico.service;

import com.medico.model.Especialidad;
import com.medico.model.Medico;
import com.medico.model.Role;
import com.medico.model.User;
import com.medico.model.ERole;

import com.medico.repository.MedicoRepository;
import com.medico.repository.RoleRepository;
import com.medico.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class MedicoService {

    private final MedicoRepository medicoRepository;

    // Para crear el usuario del médico
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public MedicoService(MedicoRepository medicoRepository,
                         UserRepository userRepository,
                         RoleRepository roleRepository,
                         PasswordEncoder passwordEncoder) {
        this.medicoRepository = medicoRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ----------------- CRUD básico -----------------
    public List<Medico> findAll() {
        return medicoRepository.findAll();
    }

    public Optional<Medico> findById(Long id) {
        return medicoRepository.findById(id);
    }

    public Medico save(Medico m) {
        return medicoRepository.save(m);
    }

    public void deleteById(Long id) {
        medicoRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return medicoRepository.existsById(id);
    }

    public long contarMedicos() {
        return medicoRepository.count();
    }

    // -------- Relación con usuario --------
    public Optional<Medico> findByUsuarioId(Long userId) {
        return medicoRepository.findByUsuario_Id(userId);
    }

    // -------- Validaciones de licencia --------
    public boolean existsByNumeroLicencia(String numeroLicencia) {
        if (numeroLicencia == null) return false;
        String normalized = numeroLicencia.trim();
        if (normalized.isEmpty()) return false;
        return medicoRepository.existsByNumeroLicencia(normalized);
    }

    public boolean existsByNumeroLicenciaAndIdNot(String numeroLicencia, Long id) {
        if (numeroLicencia == null) return false;
        String normalized = numeroLicencia.trim();
        if (normalized.isEmpty()) return false;
        return medicoRepository.existsByNumeroLicenciaAndIdNot(normalized, id);
    }

    // ---------- Búsqueda por especialidad (string a enum) ----------
    public List<Medico> findByEspecialidad(String especialidadStr) {
        if (especialidadStr == null) return Collections.emptyList();
        try {
            Especialidad esp = Especialidad.valueOf(especialidadStr.trim().toUpperCase(Locale.ROOT));
            return medicoRepository.findByEspecialidad(esp);
        } catch (IllegalArgumentException ex) {
            return Collections.emptyList();
        }
    }

    @Transactional
    public Medico saveWithAccount(Medico m) {
        // Validación/normalización mínima de licencia
        if (m.getNumeroLicencia() == null || m.getNumeroLicencia().trim().isEmpty()) {
            throw new IllegalArgumentException("El número de licencia es obligatorio");
        }
        String lic = m.getNumeroLicencia().trim();
        m.setNumeroLicencia(lic);

        // En creación, valida duplicado de licencia
        if (m.getId() == null && existsByNumeroLicencia(lic)) {
            throw new IllegalArgumentException("El número de licencia ya está registrado");
        }

        // ¿Vino usuario para crear cuenta?
        User incoming = m.getUsuario();
        if (incoming != null) {
            final String username = incoming.getUsername() == null ? "" : incoming.getUsername().trim();
            final String rawPassword = incoming.getPassword() == null ? "" : incoming.getPassword();
            final String email = m.getEmail() == null ? "" : m.getEmail().trim(); // usamos el email del médico

            if (username.isEmpty()) throw new IllegalArgumentException("El nombre de usuario es obligatorio");
            if (rawPassword.isBlank()) throw new IllegalArgumentException("La contraseña es obligatoria");
            if (email.isEmpty()) throw new IllegalArgumentException("El email del médico es obligatorio");

            // Duplicado de username (usa findByUsername que ya sueles tener)
            boolean usernameOcupado = userRepository.findByUsername(username).isPresent();
            if (usernameOcupado) {
                throw new IllegalArgumentException("El nombre de usuario ya existe");
            }

            // Obtener rol de médico con ERole (tu RoleRepository lo pide así)
            Role roleMedico = roleRepository.findByName(ERole.ROLE_MEDICO)
                    .orElseThrow(() -> new IllegalStateException("No existe el rol ROLE_MEDICO"));

            // Construir y guardar el User
            User nuevo = new User();
            nuevo.setUsername(username);
            nuevo.setEmail(email); // la entidad User exige email
            nuevo.setPassword(passwordEncoder.encode(rawPassword));
            nuevo.setRoles(Set.of(roleMedico));

            try {
                userRepository.save(nuevo);
            } catch (DataIntegrityViolationException dive) {
                // Por si el email ya existe (constraint único) devolvemos 400 y no 500
                throw new IllegalArgumentException("El email ya está registrado en otro usuario");
            }

            // Vincular al médico
            m.setUsuario(nuevo);
        }

        // Guardar médico (con o sin cuenta)
        return medicoRepository.save(m);
    }
}
