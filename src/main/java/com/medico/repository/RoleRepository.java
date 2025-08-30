package com.medico.repository;

import com.medico.model.Role;
import com.medico.model.ERole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> { 
    Optional<Role> findByName(ERole name);
}
