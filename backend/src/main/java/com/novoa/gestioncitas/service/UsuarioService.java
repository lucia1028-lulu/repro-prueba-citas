package com.novoa.gestioncitas.service;

import com.novoa.gestioncitas.dto.ModuloDTO;
import com.novoa.gestioncitas.dto.UsuarioDTO;
import com.novoa.gestioncitas.dto.UsuarioPerfilDTO;
import com.novoa.gestioncitas.dto.UsuarioSesionDTO;
import com.novoa.gestioncitas.model.Persona;
import com.novoa.gestioncitas.model.Perfil;
import com.novoa.gestioncitas.model.Usuario;
import com.novoa.gestioncitas.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import com.novoa.gestioncitas.repository.ModuloRepository;


@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaService personaService;
    private final PerfilService perfilService;
    private final ModuloRepository moduloRepository;

    private final BCryptPasswordEncoder passwordEncoder;
    

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PersonaService personaService,
                          PerfilService perfilService,
                          ModuloRepository moduloRepository,
                          BCryptPasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.personaService = personaService;
        this.perfilService = perfilService;
        this.moduloRepository = moduloRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario crearUsuario(UsuarioDTO dto) {
        Persona persona = personaService.obtenerPorId(dto.getIdPersona());
        Perfil perfil = perfilService.obtenerPorId(dto.getIdPerfil());

        Usuario usuario = new Usuario();
        usuario.setUsuario(dto.getUsuario());

        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));

        usuario.setEstado(dto.getEstado() != null && dto.getEstado() ? 1L : 0L);

        usuario.setPersona(persona);
        usuario.setPerfil(perfil);

        return usuarioRepository.save(usuario);
    }


    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }


    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }


    public Usuario obtenerPorNombreUsuario(String usuarioNombre) {
        return usuarioRepository.findByUsuario(usuarioNombre)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }


    public Usuario obtenerPorDniPersona(String dni) {
        Persona persona = personaService.obtenerPorDni(dni);

        return usuarioRepository.findAll().stream()
                .filter(u -> u.getPersona().getIdPersona()
                        .equals(persona.getIdPersona()))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado para esa persona"));
    }


    public Usuario actualizarUsuario(Long id, UsuarioDTO dto) {
        Usuario usuario = obtenerPorId(id);

        if (dto.getUsuario() != null) {
            usuario.setUsuario(dto.getUsuario());
        }

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        if (dto.getEstado() != null) {
            usuario.setEstado(dto.getEstado() ? 1L : 0L);
        }

        if (dto.getIdPersona() != null) {
            Persona persona = personaService.obtenerPorId(dto.getIdPersona());
            usuario.setPersona(persona);
        }

        if (dto.getIdPerfil() != null) {
            Perfil perfil = perfilService.obtenerPorId(dto.getIdPerfil());
            usuario.setPerfil(perfil);
        }

        return usuarioRepository.save(usuario);
    }


    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }



    public Usuario login(String username, String password) {

        Usuario usuario = usuarioRepository.findByUsuario(username)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario o contraseña incorrectos"
            ));

    if (!passwordEncoder.matches(password, usuario.getPassword())) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuario o contraseña incorrectos"
        );
    }

    if (usuario.getEstado() == null || usuario.getEstado() == 0L) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuario inactivo. Contacte al administrador"
        );
    }

    return usuario;
}
public Usuario cambiarEstado(Long id) {
    Usuario usuario = obtenerPorId(id);
    usuario.setEstado(usuario.getEstado() == 0L ? 1L : 0L);
    return usuarioRepository.save(usuario);
}
public UsuarioSesionDTO loginConPermisos(String username, String password) {

    Usuario usuario = usuarioRepository.findByUsuario(username)
        .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuario o contraseña incorrectos"
        ));

    if (!passwordEncoder.matches(password, usuario.getPassword())) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuario o contraseña incorrectos"
        );
    }

    if (usuario.getEstado() == null || usuario.getEstado() == 0L) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuario inactivo"
        );
    }

    List<ModuloDTO> modulos = moduloRepository
        .obtenerModulosPorPerfil(usuario.getPerfil().getIdPerfil())
        .stream()
        .map(m -> new ModuloDTO(
            m.getIdModulo(),
            m.getNombreModulo(),
            m.getRuta(),
            m.getIcono()
        ))
        .toList();

    UsuarioSesionDTO dto = new UsuarioSesionDTO();
    dto.setIdUsuario(usuario.getIdUsuario());
    dto.setUsuario(usuario.getUsuario());
    dto.setIdPerfil(usuario.getPerfil().getIdPerfil());
    dto.setNombrePerfil(usuario.getPerfil().getNombrePerfil());
    dto.setModulos(modulos);

    return dto;
}

public Page<Usuario> listarUsuariosPaginado(Pageable pageable) {
    return usuarioRepository.findAll(pageable);
}
public UsuarioPerfilDTO getDatosUsuario(Long idUsuario) {
    Usuario usuario = usuarioRepository.findById(idUsuario)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    return new UsuarioPerfilDTO(
            usuario.getIdUsuario(),
            usuario.getUsuario(),
            usuario.getPersona().getNombre(),
            usuario.getPersona().getApellidos(),
            usuario.getPersona().getDni(),
            usuario.getPersona().getTelefono(),
            usuario.getPersona().getCorreo(),
            usuario.getPerfil().getNombrePerfil(),
            usuario.getPerfil().getDescripcion()
    );
}
public List<Usuario> buscarAbogadosPorIdentificador(String identificador) {
    String buscado = identificador.toLowerCase();

    return usuarioRepository.findByPerfilNombrePerfilIgnoreCaseAndPersonaNombreContainingIgnoreCaseOrPersonaApellidosContainingIgnoreCaseOrPersonaDni(
        "ABOGADO", buscado, buscado, buscado
    );
}

    public List<Usuario> obtenerAbogados() {
        return usuarioRepository.findByPerfilNombrePerfilIgnoreCase("ABOGADO");
    }

}

