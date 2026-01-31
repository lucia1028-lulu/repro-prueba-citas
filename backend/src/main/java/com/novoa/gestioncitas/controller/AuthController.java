package com.novoa.gestioncitas.controller;

import com.novoa.gestioncitas.dto.LoginDTO;
import com.novoa.gestioncitas.dto.UsuarioSesionDTO;
import com.novoa.gestioncitas.service.UsuarioService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }
@PostMapping("/login")
public UsuarioSesionDTO login(@RequestBody LoginDTO dto) {
    return usuarioService.loginConPermisos(
        dto.getUsuario(),
        dto.getPassword()
    );
}

}
