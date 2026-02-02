package com.novoa.gestioncitas.service;

import com.novoa.gestioncitas.dto.ClienteDTO;
import com.novoa.gestioncitas.model.*;
import com.novoa.gestioncitas.repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import java.util.Optional;


@Service
public class ClienteService {

    private final ClienteRepository clienteRepo;
    private final PersonaRepository personaRepo;
    private final ClientePersonaRepository clientePersonaRepo;
    private final ClienteEmpresaRepository clienteEmpresaRepo;

    public ClienteService(
            ClienteRepository clienteRepo,
            PersonaRepository personaRepo,
            ClientePersonaRepository clientePersonaRepo,
            ClienteEmpresaRepository clienteEmpresaRepo
    ) {
        this.clienteRepo = clienteRepo;
        this.personaRepo = personaRepo;
        this.clientePersonaRepo = clientePersonaRepo;
        this.clienteEmpresaRepo = clienteEmpresaRepo;
    }

    // ===================== CREAR CLIENTE PERSONA =====================
    @Transactional
    public ClienteDTO crearClientePersona(ClienteDTO dto) {

        Persona persona = personaRepo.findById(dto.getIdPersona())
                .orElseThrow(() -> new RuntimeException("Persona no encontrada"));

        Cliente cliente = new Cliente();
        cliente.setTipoCliente(TipoCliente.PERSONA);
        cliente.setEstado(1L); // Estado activo
        cliente = clienteRepo.save(cliente);

        ClientePersona cp = new ClientePersona();
        cp.setCliente(cliente);
        cp.setPersona(persona);

        clientePersonaRepo.save(cp);

        dto.setIdCliente(cliente.getIdCliente());
        dto.setTipoCliente("PERSONA");
        dto.setEstado(true);

        return dto;
    }

    // ===================== CREAR CLIENTE EMPRESA =====================
    @Transactional
    public ClienteDTO crearClienteEmpresa(ClienteDTO dto) {

        Cliente cliente = new Cliente();
        cliente.setTipoCliente(TipoCliente.EMPRESA);
        cliente.setEstado(1L); // Estado activo
        cliente = clienteRepo.save(cliente);

        ClienteEmpresa empresa = new ClienteEmpresa();
        empresa.setCliente(cliente);
        empresa.setRazonSocial(dto.getRazonSocial());
        empresa.setRuc(dto.getRuc());
        empresa.setTelefono(dto.getTelefono());
        empresa.setCorreo(dto.getCorreo());
        empresa.setDireccion(dto.getDireccion());

        clienteEmpresaRepo.save(empresa);

        dto.setIdCliente(cliente.getIdCliente());
        dto.setTipoCliente("EMPRESA");
        dto.setEstado(true);

        return dto;
    }

    // ===================== LISTAR PAGINADO =====================
@Transactional(readOnly = true)
public Page<ClienteDTO> listarClientesPaginado(
        int page,
        int size,
        Boolean estado,
        TipoCliente tipoCliente,
        LocalDate fechaDesde,
        LocalDate fechaHasta
) {

    LocalDateTime desde = fechaDesde != null
            ? fechaDesde.atStartOfDay()
            : null;

    LocalDateTime hasta = fechaHasta != null
            ? fechaHasta.atTime(23, 59, 59)
            : null;

    PageRequest pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "fechaRegistro")
    );

    return clienteRepo
            .filtrarClientes(estado, tipoCliente, desde, hasta, pageable)
            .map(this::mapToDTO);
}



    // ===================== EDITAR CLIENTE EMPRESA =====================
    @Transactional
    public ClienteDTO editarClienteEmpresa(Long idCliente, ClienteDTO dto) {

        ClienteEmpresa empresa = clienteEmpresaRepo.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente empresa no encontrado"));

        empresa.setRazonSocial(dto.getRazonSocial());
        empresa.setRuc(dto.getRuc());
        empresa.setTelefono(dto.getTelefono());
        empresa.setCorreo(dto.getCorreo());
        empresa.setDireccion(dto.getDireccion());

        clienteEmpresaRepo.save(empresa);

        return dto;
    }

    // ===================== ELIMINAR (LÓGICO) =====================
    @Transactional
    public void eliminarCliente(Long idCliente) {

        Cliente cliente = clienteRepo.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        cliente.setEstado(0L); // Estado inactivo
        clienteRepo.save(cliente);
    }

    // ===================== MAPPER =====================
private ClienteDTO mapToDTO(Cliente cliente) {

    ClienteDTO dto = new ClienteDTO();

    dto.setIdCliente(cliente.getIdCliente());
    dto.setTipoCliente(cliente.getTipoCliente().name());
    dto.setEstado(cliente.getEstado() != null && cliente.getEstado() == 1L);
    dto.setFechaRegistro(cliente.getFechaRegistro());


    if (cliente.getTipoCliente() == TipoCliente.EMPRESA) {
        clienteEmpresaRepo.findById(cliente.getIdCliente()).ifPresent(e -> {
            dto.setRazonSocial(e.getRazonSocial());
            dto.setRuc(e.getRuc());
            dto.setTelefono(e.getTelefono());
            dto.setCorreo(e.getCorreo());
            dto.setDireccion(e.getDireccion());
        });
    }

    if (cliente.getTipoCliente() == TipoCliente.PERSONA) {
        clientePersonaRepo.findById(cliente.getIdCliente()).ifPresent(cp -> {
            Persona p = cp.getPersona();

            dto.setIdPersona(p.getIdPersona());
            dto.setNombre(p.getNombre());
            dto.setApellidos(p.getApellidos());
            dto.setDni(p.getDni());
            dto.setTelefonoPersona(p.getTelefono());
            dto.setCorreoPersona(p.getCorreo());
        });
    }

    return dto;
}
@Transactional(readOnly = true)
public ClienteDTO buscarClientePorIdentificador(String identificador) {
    identificador = identificador.trim(); // eliminar espacios

    Optional<ClienteDTO> clientePersona = clientePersonaRepo.findByPersona_Dni(identificador)
            .map(cp -> mapToDTO(cp.getCliente()));

    if (clientePersona.isPresent()) {
        return clientePersona.get();
    }

    Optional<ClienteDTO> clienteEmpresa = clienteEmpresaRepo.findByRuc(identificador)
            .map(ce -> mapToDTO(ce.getCliente()));

    if (clienteEmpresa.isPresent()) {
        return clienteEmpresa.get();
    }

    throw new RuntimeException("Cliente no encontrado");
}

@Transactional(readOnly = true)
public Cliente obtenerPorId(Long idCliente) {
    return clienteRepo.findById(idCliente)
            .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
}
@Transactional(readOnly = true)
public ClienteDTO obtenerClienteDTO(Long idCliente) {
    return clienteRepo.findById(idCliente)
            .map(this::mapToDTO)
            .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
}

}
