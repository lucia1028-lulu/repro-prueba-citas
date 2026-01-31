package com.novoa.gestioncitas.model;

import jakarta.persistence.*;

@Entity
@Table(name = "perfil_modulo")
@IdClass(PerfilModuloId.class)
public class PerfilModulo {

    @Id
    @ManyToOne
    @JoinColumn(name = "id_perfil")
    private Perfil perfil;

    @Id
    @ManyToOne
    @JoinColumn(name = "id_modulo")
    private Modulo modulo;

    public PerfilModulo() {}

    public PerfilModulo(Perfil perfil, Modulo modulo) {
        this.perfil = perfil;
        this.modulo = modulo;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public Modulo getModulo() {
        return modulo;
    }
}
