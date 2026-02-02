package com.novoa.gestioncitas.service;

import com.novoa.gestioncitas.model.Cliente;
import com.novoa.gestioncitas.model.TipoCliente;
import com.novoa.gestioncitas.repository.ClienteEmpresaRepository;
import com.novoa.gestioncitas.repository.ClientePersonaRepository;
import com.novoa.gestioncitas.repository.ClienteRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExcelService {

    private final ClienteRepository clienteRepo;
    private final ClienteEmpresaRepository clienteEmpresaRepo;
    private final ClientePersonaRepository clientePersonaRepo;

    public ExcelService(
            ClienteRepository clienteRepo,
            ClienteEmpresaRepository clienteEmpresaRepo,
            ClientePersonaRepository clientePersonaRepo
    ) {
        this.clienteRepo = clienteRepo;
        this.clienteEmpresaRepo = clienteEmpresaRepo;
        this.clientePersonaRepo = clientePersonaRepo;
    }

public byte[] generarExcelClientes(Boolean estado, TipoCliente tipoCliente, LocalDateTime fechaDesde, LocalDateTime fechaHasta) throws Exception {

        List<Cliente> clientes = clienteRepo
                .filtrarClientes(estado, tipoCliente, fechaDesde, fechaHasta, Pageable.unpaged())
                .getContent();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Clientes");

            // Estilo de encabezado
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            // Encabezados
            Row header = sheet.createRow(0);
            String[] columnas = {"Tipo", "Nombre / Razón Social", "DNI / RUC", "Teléfono", "Correo", "Dirección", "Estado", "Fecha Registro"};
            for (int i = 0; i < columnas.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(headerStyle);
            }

            // Datos
            int rowNum = 1;
            for (Cliente c : clientes) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(c.getTipoCliente().name());

                if (c.getTipoCliente() == TipoCliente.EMPRESA) {
                    clienteEmpresaRepo.findById(c.getIdCliente()).ifPresent(e -> {
                        row.createCell(1).setCellValue(e.getRazonSocial());
                        row.createCell(2).setCellValue(e.getRuc());
                        row.createCell(3).setCellValue(e.getTelefono() != null ? e.getTelefono() : "");
                        row.createCell(4).setCellValue(e.getCorreo() != null ? e.getCorreo() : "");
                        row.createCell(5).setCellValue(e.getDireccion() != null ? e.getDireccion() : "");
                    });
                } else {
                    clientePersonaRepo.findById(c.getIdCliente()).ifPresent(cp -> {
                        row.createCell(1).setCellValue(cp.getPersona().getNombre() + " " + cp.getPersona().getApellidos());
                        row.createCell(2).setCellValue(cp.getPersona().getDni());
                        row.createCell(3).setCellValue(cp.getPersona().getTelefono() != null ? cp.getPersona().getTelefono() : "");
                        row.createCell(4).setCellValue(cp.getPersona().getCorreo() != null ? cp.getPersona().getCorreo() : "");
                        row.createCell(5).setCellValue("");
                    });
                }

                row.createCell(6).setCellValue(c.getEstado() != null && c.getEstado() == 1L ? "Activo" : "Inactivo");
                row.createCell(7).setCellValue(c.getFechaRegistro() != null ? c.getFechaRegistro().toString() : "");
            }

            // Autoajustar columnas
            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                return out.toByteArray();
            }
        }
    }
}
