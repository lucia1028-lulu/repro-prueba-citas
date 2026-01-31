package com.novoa.gestioncitas.repository;

import com.novoa.gestioncitas.model.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
    List<Perfil> findByNombrePerfilContainingIgnoreCase(String nombre);

    List<Perfil> findByEstadoTrue();

    List<Perfil> findByNombrePerfilContainingIgnoreCaseAndEstadoTrue(String nombre);
}
