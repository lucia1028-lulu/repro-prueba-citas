package com.novoa.gestioncitas.service;

import com.novoa.gestioncitas.dto.ClienteDTO;
import com.novoa.gestioncitas.model.Cita;
import com.novoa.gestioncitas.model.Cliente;
import com.novoa.gestioncitas.model.EstadoCita;
import com.novoa.gestioncitas.model.Usuario;
import com.novoa.gestioncitas.repository.CitaRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class CitaService {

    private final CitaRepository citaRepo;
    private final UsuarioService usuarioService;
    private final ClienteService clienteService;

    public CitaService(CitaRepository citaRepo,
                       UsuarioService usuarioService,
                       ClienteService clienteService) {
        this.citaRepo = citaRepo;
        this.usuarioService = usuarioService;
        this.clienteService = clienteService;
    }

    // ================= LISTAR TODAS LAS CITAS =================
    public List<Cita> listarCitas() {
        return citaRepo.findAll();
    }

    // ================= CREAR CITA =================
    @Transactional
    public Cita crearCita(String identificadorCliente, Long idAbogado, LocalDate fecha, LocalTime hora, String motivo) {

        // Buscar cliente por DNI o RUC
        ClienteDTO clienteDTO = clienteService.buscarClientePorIdentificador(identificadorCliente);

        // Obtener objeto Cliente desde el servicio
        Cliente cliente = clienteService.obtenerPorId(clienteDTO.getIdCliente());

        // Obtener abogado por id usando UsuarioService
        Usuario abogado = usuarioService.obtenerPorId(idAbogado);

        if (!abogado.getPerfil().getNombrePerfil().equalsIgnoreCase("Abogado")) {
            throw new RuntimeException("El usuario seleccionado no es un abogado");
        }

        // Crear cita
        Cita cita = new Cita();
        cita.setCliente(cliente);
        cita.setAbogado(abogado);
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setMotivo(motivo);
        cita.setEstado(EstadoCita.PENDIENTE);

        return citaRepo.save(cita);
    }

    // ================= ACTUALIZAR CITA =================
    @Transactional
    public Cita actualizarCita(Long id, Cita datos) {
        Cita cita = citaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        if (datos.getFecha() != null) cita.setFecha(datos.getFecha());
        if (datos.getHora() != null) cita.setHora(datos.getHora());
        if (datos.getMotivo() != null) cita.setMotivo(datos.getMotivo());
        if (datos.getEstado() != null) cita.setEstado(datos.getEstado());

        return citaRepo.save(cita);
    }

    // ================= CANCELAR CITA =================
    @Transactional
    public Cita cancelarCita(Long id) {
        Cita cita = citaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));
        cita.setEstado(EstadoCita.CANCELADA);
        return citaRepo.save(cita);
    }

    // ================= ELIMINAR CITA =================
    @Transactional
    public void eliminarCita(Long id) {
        citaRepo.deleteById(id);
    }

public Page<Cita> listarCitasPaginadas(int pagina, int tamaño, Long idCliente, Long idAbogado, EstadoCita estado) {
    // Orden descendente por idCita
    Pageable pageable = PageRequest.of(pagina, tamaño, Sort.by(Sort.Direction.DESC, "idCita"));

    if (idCliente != null && idAbogado != null && estado != null) {
        return citaRepo.findByClienteIdClienteAndAbogadoIdUsuarioAndEstado(idCliente, idAbogado, estado, pageable);
    } else if (idCliente != null && idAbogado != null) {
        return citaRepo.findByClienteIdClienteAndAbogadoIdUsuario(idCliente, idAbogado, pageable);
    } else if (idCliente != null && estado != null) {
        return citaRepo.findByClienteIdClienteAndEstado(idCliente, estado, pageable);
    } else if (idAbogado != null && estado != null) {
        return citaRepo.findByAbogadoIdUsuarioAndEstado(idAbogado, estado, pageable);
    } else if (idCliente != null) {
        return citaRepo.findByClienteIdCliente(idCliente, pageable);
    } else if (idAbogado != null) {
        return citaRepo.findByAbogadoIdUsuario(idAbogado, pageable);
    } else if (estado != null) {
        return citaRepo.findByEstado(estado, pageable);
    } else {
        return citaRepo.findAll(pageable);
    }
}
    
}
