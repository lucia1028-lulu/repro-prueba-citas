package com.novoa.gestioncitas.dto;

import java.util.List;

public class PermisosDTO {

    private List<Long> modulos;

    public PermisosDTO() {
    }

    public PermisosDTO(List<Long> modulos) {
        this.modulos = modulos;
    }

    public List<Long> getModulos() {
        return modulos;
    }

    public void setModulos(List<Long> modulos) {
        this.modulos = modulos;
    }
}
