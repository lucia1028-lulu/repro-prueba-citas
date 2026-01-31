package com.novoa.gestioncitas.service;

import com.novoa.gestioncitas.dto.AbogadoDTO;
import com.novoa.gestioncitas.dto.CitaDTO;
import com.novoa.gestioncitas.dto.ClienteDTO;
import com.novoa.gestioncitas.model.Cita;
import com.novoa.gestioncitas.model.Usuario;

public class CitaMapper {

    private final ClienteService clienteService;

    public CitaMapper(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    public CitaDTO toDTO(Cita cita) {
        if (cita == null) return null;

        CitaDTO dto = new CitaDTO();
        dto.setIdCita(cita.getIdCita());
        dto.setFecha(cita.getFecha().toString());
        dto.setHora(cita.getHora().toString());
        dto.setMotivo(cita.getMotivo());


        if (cita.getEstado() != null) {
                dto.setEstado(cita.getEstado().name()); 
        }

        if (cita.getCliente() != null) {
            ClienteDTO clienteDTO = clienteService.obtenerClienteDTO(cita.getCliente().getIdCliente());
            dto.setCliente(clienteDTO);
        }

        Usuario abogado = cita.getAbogado();
        if (abogado != null && abogado.getPersona() != null) {
            AbogadoDTO abogadoDTO = new AbogadoDTO();
            abogadoDTO.setIdUsuario(abogado.getIdUsuario());
            abogadoDTO.setNombre(abogado.getPersona().getNombre());
            abogadoDTO.setApellidos(abogado.getPersona().getApellidos());
            abogadoDTO.setDni(abogado.getPersona().getDni());
            dto.setAbogado(abogadoDTO);
        }

        return dto;
    }
}
