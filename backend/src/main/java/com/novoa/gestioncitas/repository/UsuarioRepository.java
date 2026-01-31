package com.novoa.gestioncitas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.novoa.gestioncitas.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsuario(String usuario);

    // Retorna todos los usuarios cuyo perfil es 'Abogado'
    List<Usuario> findByPerfilNombrePerfilIgnoreCase(String nombrePerfil);

    // Retorna abogados filtrando por nombre o apellido
    List<Usuario> findByPerfilNombrePerfilIgnoreCaseAndPersonaNombreContainingIgnoreCaseOrPersonaApellidosContainingIgnoreCase(
            String nombrePerfil, String nombre, String apellido);
    
List<Usuario> findByPerfilNombrePerfilIgnoreCaseAndPersonaNombreContainingIgnoreCaseOrPersonaApellidosContainingIgnoreCaseOrPersonaDni(
    String nombrePerfil, String nombre, String apellido, String dni
);

}
