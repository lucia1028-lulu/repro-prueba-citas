package com.novoa.gestioncitas.dto;

public class CitaDTO {

    private Long idCita;
    private String fecha; 
    private String hora;  
    private String motivo;

    private String estado; 
    
    private ClienteDTO cliente; 
    private AbogadoDTO abogado; 


    public Long getIdCita() { return idCita; }
    public void setIdCita(Long idCita) { this.idCita = idCita; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public ClienteDTO getCliente() { return cliente; }
    public void setCliente(ClienteDTO cliente) { this.cliente = cliente; }

    public AbogadoDTO getAbogado() { return abogado; }
    public void setAbogado(AbogadoDTO abogado) { this.abogado = abogado; }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    
}
