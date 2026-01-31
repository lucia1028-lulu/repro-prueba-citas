package com.novoa.gestioncitas.controller;

import com.novoa.gestioncitas.model.Perfil;
import com.novoa.gestioncitas.service.PerfilService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/perfiles")
@CrossOrigin(origins = "http://localhost:5173") 
public class PerfilController {

    private final PerfilService service;

    public PerfilController(PerfilService service) {
        this.service = service;
    }


    @GetMapping
    public List<Perfil> listar() {
        return service.listarPerfiles();
    }

    @GetMapping("/activos")
    public List<Perfil> listarActivos() {
        return service.listarPerfilesActivos();
    }

    @GetMapping("/buscar")
    public List<Perfil> buscarPorNombre(@RequestParam String nombre) {
        return service.buscarPorNombre(nombre);
    }


    @PostMapping
    public Perfil crear(@RequestBody Perfil perfil) {
        return service.crearPerfil(perfil);
    }


    @PutMapping("/{id}")
    public Perfil editar(@PathVariable Long id, @RequestBody Perfil datos) {
        return service.editarPerfil(id, datos);
    }


    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminarPerfil(id);
    }


    @PutMapping("/estado/{id}")
    public Perfil cambiarEstado(@PathVariable Long id) {
        return service.cambiarEstado(id);
    }
}
