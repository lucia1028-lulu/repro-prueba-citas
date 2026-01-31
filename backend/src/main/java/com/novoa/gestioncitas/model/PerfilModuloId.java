package com.novoa.gestioncitas.model;

import java.io.Serializable;
import java.util.Objects;

public class PerfilModuloId implements Serializable {

    private Long perfil;
    private Long modulo;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PerfilModuloId)) return false;
        PerfilModuloId that = (PerfilModuloId) o;
        return Objects.equals(perfil, that.perfil)
                && Objects.equals(modulo, that.modulo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(perfil, modulo);
    }
}
