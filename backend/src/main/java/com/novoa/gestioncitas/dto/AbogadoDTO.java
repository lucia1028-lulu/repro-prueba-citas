package com.novoa.gestioncitas.dto;

import com.novoa.gestioncitas.model.Usuario;

public class AbogadoDTO {

    private Long idUsuario;
    private String nombre;
    private String apellidos;
    private String dni;


    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public AbogadoDTO mapearAbogadoDTO(Usuario usuario) {
    if (usuario == null) return null;

    AbogadoDTO dto = new AbogadoDTO();
    dto.setIdUsuario(usuario.getIdUsuario());
    dto.setNombre(usuario.getPersona().getNombre());      
    dto.setApellidos(usuario.getPersona().getApellidos());
    dto.setDni(usuario.getPersona().getDni());        
    return dto;
}

}
