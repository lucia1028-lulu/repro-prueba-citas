package com.novoa.gestioncitas.repository;

import com.novoa.gestioncitas.model.ClienteEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteEmpresaRepository extends JpaRepository<ClienteEmpresa, Long> {

    Optional<ClienteEmpresa> findByRuc(String ruc);

    boolean existsByRuc(String ruc);
    
}
