package com.novoa.gestioncitas.repository;

import com.novoa.gestioncitas.model.PerfilModulo;
import com.novoa.gestioncitas.model.PerfilModuloId;
import org.springframework.data.jpa.repository.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface PerfilModuloRepository
        extends JpaRepository<PerfilModulo, PerfilModuloId> {

    @Query("""
        SELECT pm.modulo.idModulo
        FROM PerfilModulo pm
        WHERE pm.perfil.idPerfil = :idPerfil
    """)
    List<Long> findModulosByPerfil(Long idPerfil);

    @Modifying
    @Transactional
    @Query("DELETE FROM PerfilModulo pm WHERE pm.perfil.idPerfil = :idPerfil")
    void deleteByPerfil(Long idPerfil);
}
