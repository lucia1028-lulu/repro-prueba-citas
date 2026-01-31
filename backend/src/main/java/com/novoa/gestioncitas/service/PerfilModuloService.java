package com.novoa.gestioncitas.service;

import com.novoa.gestioncitas.model.*;
import com.novoa.gestioncitas.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PerfilModuloService {

    private final ModuloRepository moduloRepo;
    private final PerfilRepository perfilRepo;
    private final PerfilModuloRepository perfilModuloRepo;

    public PerfilModuloService(
            ModuloRepository moduloRepo,
            PerfilRepository perfilRepo,
            PerfilModuloRepository perfilModuloRepo) {
        this.moduloRepo = moduloRepo;
        this.perfilRepo = perfilRepo;
        this.perfilModuloRepo = perfilModuloRepo;
    }

    public List<Modulo> listarModulos() {
        return moduloRepo.findAll();
    }

    public List<Long> obtenerPermisos(Long idPerfil) {
        return perfilModuloRepo.findModulosByPerfil(idPerfil);
    }

    @Transactional
    public void guardarPermisos(Long idPerfil, List<Long> modulos) {

        perfilModuloRepo.deleteByPerfil(idPerfil);

        Perfil perfil = perfilRepo.findById(idPerfil)
                .orElseThrow(() -> new RuntimeException("Perfil no existe"));

        for (Long idModulo : modulos) {
            Modulo modulo = moduloRepo.findById(idModulo)
                    .orElseThrow(() -> new RuntimeException("Modulo no existe"));
            perfilModuloRepo.save(new PerfilModulo(perfil, modulo));
        }
    }
}
