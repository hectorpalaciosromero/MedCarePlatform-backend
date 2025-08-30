package com.medico.service;

import com.medico.model.ERole;
import com.medico.model.Role;
import com.medico.model.User;
import com.medico.repository.RoleRepository;
import com.medico.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Override
    public void run(String... args) throws Exception {
        // Crear roles si no existen
        if (roleRepository.count() == 0) {
            Role roleAdmin = new Role(ERole.ROLE_ADMIN);
            Role roleMedico = new Role(ERole.ROLE_MEDICO);
            Role rolePaciente = new Role(ERole.ROLE_PACIENTE);
            
            roleRepository.save(roleAdmin);
            roleRepository.save(roleMedico);
            roleRepository.save(rolePaciente);
        }

        // Crear usuario admin si no existe
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User("admin", "admin@medico.com", 
                                 encoder.encode("admin123"));
            
            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("Error: Role no encontrado."));
            roles.add(adminRole);
            
            admin.setRoles(roles);
            userRepository.save(admin);
        }
    }
}