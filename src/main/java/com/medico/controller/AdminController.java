package com.medico.controller;

import com.medico.dto.MessageResponse;
import com.medico.model.User;
import com.medico.repository.UserRepository;
import com.medico.service.CitaService;
import com.medico.service.MedicoService;
import com.medico.service.PacienteService;
import com.medico.service.RecetaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PacienteService pacienteService;
    
    @Autowired
    private MedicoService medicoService;
    
    @Autowired
    private CitaService citaService;
    
    @Autowired
    private RecetaService recetaService;

    @GetMapping("/estadisticas")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> getEstadisticas() {
        Map<String, Object> estadisticas = new HashMap<>();
        
   
        estadisticas.put("totalMedicos", medicoService.contarMedicos());
        estadisticas.put("citasHoy", citaService.contarCitasPorFecha(LocalDate.now()));
        estadisticas.put("citasCompletadasMes", citaService.contarCitasCompletadasEsteMes());
        estadisticas.put("citasCanceladasMes", citaService.contarCitasCanceladasEsteMes());
        estadisticas.put("recetasEmitidasMes", recetaService.contarRecetasEsteMes());
        
        return estadisticas;
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PutMapping("/usuarios/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUserRoles(@PathVariable Long id, @RequestBody Map<String, List<String>> roleRequest) {
        Optional<User> userOpt = userRepository.findById(id);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            return ResponseEntity.ok(new MessageResponse("Roles actualizados correctamente"));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getSystemLogs() {
        return ResponseEntity.ok().body("Endpoint de logs - Implementar según necesidades");
    }
}