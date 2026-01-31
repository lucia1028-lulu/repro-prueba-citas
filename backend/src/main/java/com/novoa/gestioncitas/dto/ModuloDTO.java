package com.novoa.gestioncitas.dto;

public class ModuloDTO {

    private Long idModulo;
    private String nombreModulo;
    private String ruta;
    private String icono;

    public ModuloDTO() {
    }

    public ModuloDTO(Long idModulo, String nombreModulo, String ruta, String icono) {
        this.idModulo = idModulo;
        this.nombreModulo = nombreModulo;
        this.ruta = ruta;
        this.icono = icono;
    }

    public Long getIdModulo() {
        return idModulo;
    }

    public void setIdModulo(Long idModulo) {
        this.idModulo = idModulo;
    }

    public String getNombreModulo() {
        return nombreModulo;
    }

    public void setNombreModulo(String nombreModulo) {
        this.nombreModulo = nombreModulo;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public String getIcono() {
        return icono;
    }

    public void setIcono(String icono) {
        this.icono = icono;
    }
}
