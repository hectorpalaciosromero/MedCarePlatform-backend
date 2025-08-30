package com.medico.controller;

import com.medico.dto.JwtResponse;
import com.medico.dto.LoginRequest;
import com.medico.dto.MessageResponse;
import com.medico.dto.SignupRequest;
import com.medico.model.*;
import com.medico.repository.AlergiaRepository;          
import com.medico.repository.MedicoRepository;
import com.medico.repository.PacienteRepository;
import com.medico.repository.RoleRepository;
import com.medico.repository.UserRepository;
import com.medico.security.JwtUtils;
import com.medico.service.UserDetailsImpl;
import com.medico.service.UserDetailsServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600, allowCredentials = "true")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private MedicoRepository medicoRepository;
    @Autowired private UserDetailsServiceImpl userDetailsService;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtUtils jwtUtils;

    @Autowired private AlergiaRepository alergiaRepository;

    // ===================== LOGIN =====================
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(), loginRequest.getPassword()
                )
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return ResponseEntity.ok(
                new JwtResponse(
                        jwt,
                        userDetails.getId(),
                        userDetails.getUsername(),
                        userDetails.getEmail(),
                        roles
                )
        );
    }

    // ===================== REGISTER =====================
    @PostMapping("/register")
    @Transactional
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {

        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Username is already taken!"));
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        // Crear usuario
        User user = new User(
                signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword())
        );

        // Roles
        Set<String> strRoles = signUpRequest.getRole();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null) {
            Role userRole = roleRepository.findByName(ERole.ROLE_PACIENTE)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            roles.add(userRole);
        } else {
            strRoles.forEach(role -> {
                switch (role) {
                    case "admin" -> roles.add(
                            roleRepository.findByName(ERole.ROLE_ADMIN)
                                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."))
                    );
                    case "medico" -> roles.add(
                            roleRepository.findByName(ERole.ROLE_MEDICO)
                                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."))
                    );
                    default -> roles.add(
                            roleRepository.findByName(ERole.ROLE_PACIENTE)
                                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."))
                    );
                }
            });
        }

        user.setRoles(roles);
        User savedUser = userRepository.save(user);

        // Crear perfil PACIENTE
        if (roles.stream().anyMatch(r -> r.getName() == ERole.ROLE_PACIENTE)) {
            Paciente paciente = new Paciente();
            paciente.setUsuario(savedUser);

            paciente.setNombre(signUpRequest.getNombre() != null ? signUpRequest.getNombre() : "");
            paciente.setApellido(signUpRequest.getApellido() != null ? signUpRequest.getApellido() : "");
            paciente.setNumeroIdentificacion(signUpRequest.getNumeroIdentificacion());

            if (signUpRequest.getFechaNacimiento() != null && !signUpRequest.getFechaNacimiento().isBlank()) {
                paciente.setFechaNacimiento(LocalDate.parse(signUpRequest.getFechaNacimiento())); // 'YYYY-MM-DD'
            }

            paciente.setTelefono(signUpRequest.getTelefono());
            paciente.setDireccion(signUpRequest.getDireccion());

            // setear alergias si vinieron IDs desde el front
            if (signUpRequest.getAlergiaIds() != null && !signUpRequest.getAlergiaIds().isEmpty()) {
                List<Alergia> alergias = alergiaRepository.findAllById(signUpRequest.getAlergiaIds());
                paciente.setAlergias(new HashSet<>(alergias));
            }

            pacienteRepository.save(paciente);
        }

        // Crear perfil MEDICO
        if (roles.stream().anyMatch(r -> r.getName() == ERole.ROLE_MEDICO)) {
            Medico medico = new Medico();
            medico.setUsuario(savedUser);
            medico.setNombre(signUpRequest.getNombre() != null ? signUpRequest.getNombre() : "");
            medico.setApellido(signUpRequest.getApellido() != null ? signUpRequest.getApellido() : "");
            medico.setEstado(EstadoDoctor.ACTIVO);
            medico.setDisponible(true);
            medico.setNumeroLicencia("PENDIENTE");
            medico.setEspecialidad(Especialidad.MEDICINA_GENERAL);
            medicoRepository.save(medico);
        }

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }

    // ===================== REFRESH TOKEN =====================
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7);

            if (jwtUtils.validateJwtToken(jwt)) {
                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                Authentication authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );

                String newJwt = jwtUtils.generateJwtToken(authentication);

                return ResponseEntity.ok(
                        new JwtResponse(
                                newJwt,
                                ((UserDetailsImpl) userDetails).getId(),
                                userDetails.getUsername(),
                                ((UserDetailsImpl) userDetails).getEmail(),
                                userDetails.getAuthorities()
                                        .stream()
                                        .map(item -> item.getAuthority())
                                        .collect(Collectors.toList())
                        )
                );
            }
        }

        return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid token"));
    }
}
