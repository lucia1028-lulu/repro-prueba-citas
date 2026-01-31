package com.novoa.gestioncitas.controller;

import com.novoa.gestioncitas.dto.ClienteDTO;
import com.novoa.gestioncitas.model.TipoCliente;
import com.novoa.gestioncitas.service.ClienteService;
import com.novoa.gestioncitas.service.ExcelService;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "http://localhost:5173")
public class ClienteController {

    private final ClienteService clienteService;
    private final ExcelService excelService;


    public ClienteController(ClienteService clienteService, ExcelService excelService) {
        this.clienteService = clienteService;
        this.excelService = excelService;
    }
    // ===================== CREAR CLIENTE PERSONA =====================
    @PostMapping("/persona")
    public ResponseEntity<ClienteDTO> crearClientePersona(@RequestBody ClienteDTO dto) {
        return ResponseEntity.ok(clienteService.crearClientePersona(dto));
    }

    // ===================== CREAR CLIENTE EMPRESA =====================
    @PostMapping("/empresa")
    public ResponseEntity<ClienteDTO> crearClienteEmpresa(@RequestBody ClienteDTO dto) {
        return ResponseEntity.ok(clienteService.crearClienteEmpresa(dto));
    }

    // ===================== LISTAR CLIENTES PAGINADO =====================
@GetMapping
public ResponseEntity<Page<ClienteDTO>> listarClientesPaginado(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) Boolean estado,
        @RequestParam(required = false) TipoCliente tipoCliente,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                LocalDate fechaDesde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                LocalDate fechaHasta
) {
    return ResponseEntity.ok(
            clienteService.listarClientesPaginado(
                    page,
                    size,
                    estado,
                    tipoCliente,
                    fechaDesde,
                    fechaHasta
            )
    );
}


    // ===================== EDITAR CLIENTE EMPRESA =====================
    @PutMapping("/empresa/{id}")
    public ResponseEntity<ClienteDTO> editarClienteEmpresa(
            @PathVariable Long id,
            @RequestBody ClienteDTO dto
    ) {
        return ResponseEntity.ok(
                clienteService.editarClienteEmpresa(id, dto)
        );
    }

    // ===================== ELIMINAR CLIENTE (LÓGICO) =====================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable Long id) {
        clienteService.eliminarCliente(id);
        return ResponseEntity.ok().build();
    }
    


@GetMapping("/exportar-excel")
public ResponseEntity<byte[]> exportarExcel(
        @RequestParam(required = false) Boolean estado,
        @RequestParam(required = false) TipoCliente tipoCliente,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta
) {
    try {
        // Convertir LocalDate a LocalDateTime
        LocalDateTime desde = (fechaDesde != null) ? fechaDesde.atStartOfDay() : null;
        LocalDateTime hasta = (fechaHasta != null) ? fechaHasta.atTime(23, 59, 59) : null;

        byte[] excel = excelService.generarExcelClientes(estado, tipoCliente, desde, hasta);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=clientes.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excel);

    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(500).build();
    }
}
// ===================== BUSCAR CLIENTE POR DNI O RUC =====================
@GetMapping("/buscar")
public ResponseEntity<ClienteDTO> buscarCliente(@RequestParam String identificador) {
    try {
        ClienteDTO cliente = clienteService.buscarClientePorIdentificador(identificador);
        return ResponseEntity.ok(cliente);
    } catch (RuntimeException e) {
        return ResponseEntity.notFound().build();
    }
}

}
