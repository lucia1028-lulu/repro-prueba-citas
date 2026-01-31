package com.novoa.gestioncitas.repository;

import com.novoa.gestioncitas.model.Modulo;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ModuloRepository extends JpaRepository<Modulo, Long> {

    @Query(value = """
        SELECT m.*
        FROM modulo m
        JOIN perfil_modulo pm ON m.id_modulo = pm.id_modulo
        WHERE pm.id_perfil = :idPerfil
    """, nativeQuery = true)
    List<Modulo> obtenerModulosPorPerfil(@Param("idPerfil") Long idPerfil);
}
