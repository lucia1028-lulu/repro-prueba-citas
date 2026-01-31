package com.novoa.gestioncitas.repository;

import com.novoa.gestioncitas.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {
    boolean existsByDni(String dni);
    boolean existsByCorreo(String correo);
    Optional<Persona> findByDni(String dni);
}
