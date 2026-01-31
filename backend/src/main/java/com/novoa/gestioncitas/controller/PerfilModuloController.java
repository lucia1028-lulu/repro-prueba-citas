package com.novoa.gestioncitas.controller;

import com.novoa.gestioncitas.dto.PermisosDTO;
import com.novoa.gestioncitas.model.Modulo;
import com.novoa.gestioncitas.service.PerfilModuloService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/perfiles")
@CrossOrigin(origins = "http://localhost:5173")
public class PerfilModuloController {

    private final PerfilModuloService service;

    public PerfilModuloController(PerfilModuloService service) {
        this.service = service;
    }

    @GetMapping("/modulos")
    public List<Modulo> listarModulos() {
        return service.listarModulos();
    }

    @GetMapping("/{id}/modulos")
    public List<Long> permisosPorPerfil(@PathVariable Long id) {
        return service.obtenerPermisos(id);
    }

    @PostMapping("/{id}/modulos")
    public void guardarPermisos(
            @PathVariable Long id,
            @RequestBody PermisosDTO dto
    ) {
        service.guardarPermisos(id, dto.getModulos());
    }
}
