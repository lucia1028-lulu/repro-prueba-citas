package com.novoa.gestioncitas.repository;

import com.novoa.gestioncitas.model.Cita;
import com.novoa.gestioncitas.model.EstadoCita;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    // Paginación y filtros opcionales
    Page<Cita> findByClienteIdCliente(Long idCliente, Pageable pageable);
    Page<Cita> findByAbogadoIdUsuario(Long idAbogado, Pageable pageable);
    Page<Cita> findByEstado(EstadoCita estado, Pageable pageable);

    Page<Cita> findByClienteIdClienteAndAbogadoIdUsuario(Long idCliente, Long idAbogado, Pageable pageable);
    Page<Cita> findByClienteIdClienteAndEstado(Long idCliente, EstadoCita estado, Pageable pageable);
    Page<Cita> findByAbogadoIdUsuarioAndEstado(Long idAbogado, EstadoCita estado, Pageable pageable);
    Page<Cita> findByClienteIdClienteAndAbogadoIdUsuarioAndEstado(Long idCliente, Long idAbogado, EstadoCita estado, Pageable pageable);
}
