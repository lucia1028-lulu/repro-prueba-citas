package com.novoa.gestioncitas.repository;

import com.novoa.gestioncitas.model.ClientePersona;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClientePersonaRepository extends JpaRepository<ClientePersona, Long> {
    Optional<ClientePersona> findByPersona_Dni(String dni);
}
