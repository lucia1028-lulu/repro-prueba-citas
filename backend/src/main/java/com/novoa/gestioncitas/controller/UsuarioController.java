package com.novoa.gestioncitas.controller;

import com.novoa.gestioncitas.dto.UsuarioDTO;
import com.novoa.gestioncitas.dto.UsuarioPerfilDTO;
import com.novoa.gestioncitas.model.Usuario;
import com.novoa.gestioncitas.service.UsuarioService;

import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:5173")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public Usuario crearUsuario(@RequestBody UsuarioDTO dto) {
        return usuarioService.crearUsuario(dto);
    }

    @GetMapping("/paginado")
    public Page<Usuario> listarUsuariosPaginado(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return usuarioService.listarUsuariosPaginado(pageable);
    }

    @GetMapping("/{id}")
    public Usuario obtenerPorId(@PathVariable Long id) {
        return usuarioService.obtenerPorId(id);
    }

    @GetMapping("/nombre/{usuario}")
    public Usuario obtenerPorNombre(@PathVariable String usuario) {
        return usuarioService.obtenerPorNombreUsuario(usuario);
    }

    @GetMapping("/dni/{dni}")
    public Usuario obtenerPorDniPersona(@PathVariable String dni) {
        return usuarioService.obtenerPorDniPersona(dni);
    }

    @PutMapping("/{id}")
    public Usuario actualizarUsuario(@PathVariable Long id, @RequestBody UsuarioDTO dto) {
        return usuarioService.actualizarUsuario(id, dto);
    }

    @DeleteMapping("/{id}")
    public void eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
    }
    @PutMapping("/estado/{id}")
    public Usuario cambiarEstado(@PathVariable Long id) {
        return usuarioService.cambiarEstado(id);
    }

    @GetMapping("/{id}/perfil")
    public UsuarioPerfilDTO getUsuarioPerfil(@PathVariable Long id) {
        return usuarioService.getDatosUsuario(id);
    }
    @GetMapping("/abogados/buscar")
    public List<Usuario> buscarAbogados(@RequestParam String identificador) {
        return usuarioService.buscarAbogadosPorIdentificador(identificador);
    }
    @GetMapping("/abogados")
    public List<Usuario> listarAbogados() {
        return usuarioService.obtenerAbogados();
    }
}
