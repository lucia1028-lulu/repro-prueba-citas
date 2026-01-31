package com.novoa.gestioncitas.repository;

import com.novoa.gestioncitas.model.Cliente;
import com.novoa.gestioncitas.model.TipoCliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

@Query("""
    SELECT c FROM Cliente c
    WHERE (:estado IS NULL OR c.estado = :estado)
    AND (:tipoCliente IS NULL OR c.tipoCliente = :tipoCliente)
    AND (:fechaDesde IS NULL OR c.fechaRegistro >= :fechaDesde)
    AND (:fechaHasta IS NULL OR c.fechaRegistro <= :fechaHasta)
""")
Page<Cliente> filtrarClientes(
        @Param("estado") Boolean estado,
        @Param("tipoCliente") TipoCliente tipoCliente,
        @Param("fechaDesde") LocalDateTime fechaDesde,
        @Param("fechaHasta") LocalDateTime fechaHasta,
        Pageable pageable
);

}
