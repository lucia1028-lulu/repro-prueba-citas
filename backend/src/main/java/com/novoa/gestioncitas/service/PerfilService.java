package com.novoa.gestioncitas.service;

import com.novoa.gestioncitas.model.Perfil;
import com.novoa.gestioncitas.repository.PerfilRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PerfilService {

    private final PerfilRepository perfilRepo;

    public PerfilService(PerfilRepository perfilRepo) {
        this.perfilRepo = perfilRepo;
    }

 
    public List<Perfil> listarPerfiles() {
        return perfilRepo.findAll();
    }

  
    public List<Perfil> buscarPorNombre(String nombre) {
        return perfilRepo.findByNombrePerfilContainingIgnoreCase(nombre);
    }


    public Perfil crearPerfil(Perfil perfil) {
        return perfilRepo.save(perfil);
    }


    public Perfil editarPerfil(Long id, Perfil datos) {
        Perfil perfil = perfilRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Perfil no encontrado"));
        perfil.setNombrePerfil(datos.getNombrePerfil());
        perfil.setDescripcion(datos.getDescripcion());
        return perfilRepo.save(perfil);
    }


    public void eliminarPerfil(Long id) {
        perfilRepo.deleteById(id);
    }


    public Perfil cambiarEstado(Long id) {
        Perfil perfil = perfilRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Perfil no encontrado"));
        Long estadoActual = perfil.getEstado();
        perfil.setEstado(estadoActual != null && estadoActual == 0L ? 1L : 0L);
        return perfilRepo.save(perfil);
    }


    public Perfil obtenerPorId(Long id) {
        return perfilRepo.findById(id)
        .orElseThrow(() -> new RuntimeException("Perfil no encontrado"));
    }


    public List<Perfil> listarPerfilesActivos() {
        return perfilRepo.findByEstadoTrue();
    }



    public List<Perfil> buscarPerfilesActivosPorNombre(String nombre) {
        return perfilRepo.findByNombrePerfilContainingIgnoreCaseAndEstadoTrue(nombre);
    }

}
