package com.novoa.gestioncitas.controller;

import com.novoa.gestioncitas.dto.CitaDTO;
import com.novoa.gestioncitas.model.Cita;
import com.novoa.gestioncitas.model.EstadoCita;
import com.novoa.gestioncitas.service.CitaMapper;
import com.novoa.gestioncitas.service.CitaService;
import com.novoa.gestioncitas.service.ClienteService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "http://localhost:5173")
public class CitaController {

    private final CitaService citaService;
    private final CitaMapper citaMapper;

    public CitaController(CitaService citaService, ClienteService clienteService) {
        this.citaService = citaService;
        this.citaMapper = new CitaMapper(clienteService); 
    }


    @GetMapping
    public ResponseEntity<Page<CitaDTO>> listarCitas(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamaño,
            @RequestParam(required = false) Long idCliente,
            @RequestParam(required = false) Long idAbogado,
            @RequestParam(required = false) EstadoCita estado
    ) {
        Page<Cita> citas = citaService.listarCitasPaginadas(pagina, tamaño, idCliente, idAbogado, estado);


        Page<CitaDTO> citasDTO = citas.map(citaMapper::toDTO);

        return ResponseEntity.ok(citasDTO);
    }

    // ================= CREAR CITA =================
    @PostMapping
    public ResponseEntity<Cita> crearCita(@RequestBody CitaDTO dto) {
        String identificadorCliente;
        if ("PERSONA".equalsIgnoreCase(dto.getCliente().getTipoCliente())) {
            identificadorCliente = dto.getCliente().getDni();
        } else { 
            identificadorCliente = dto.getCliente().getRuc();
        }
    
        Cita cita = citaService.crearCita(

            identificadorCliente,
            dto.getAbogado().getIdUsuario(),
            LocalDate.parse(dto.getFecha()),
            LocalTime.parse(dto.getHora()),
            dto.getMotivo()
        );
        return new ResponseEntity<>(cita, HttpStatus.CREATED);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Cita> actualizarCita(@PathVariable Long id, @RequestBody Cita datos) {
        Cita citaActualizada = citaService.actualizarCita(id, datos);
        return ResponseEntity.ok(citaActualizada);
    }

    // ================= CANCELAR CITA =================
    @PutMapping("/cancelar/{id}")
    public ResponseEntity<Cita> cancelarCita(@PathVariable Long id) {
        Cita citaCancelada = citaService.cancelarCita(id);
        return ResponseEntity.ok(citaCancelada);
    }

    // ================= ELIMINAR CITA =================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCita(@PathVariable Long id) {
        citaService.eliminarCita(id);
        return ResponseEntity.noContent().build();
    }

    // ================= FILTRAR CITAS =================
    @GetMapping("/filtrar")
    public ResponseEntity<Page<Cita>> filtrarCitas(
            @RequestParam(required = false) Long idCliente,
            @RequestParam(required = false) Long idAbogado,
            @RequestParam(required = false) EstadoCita estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamaño
    ) {
        Page<Cita> citas = citaService.listarCitasPaginadas(pagina, tamaño, idCliente, idAbogado, estado);
        return ResponseEntity.ok(citas);
    }
}
