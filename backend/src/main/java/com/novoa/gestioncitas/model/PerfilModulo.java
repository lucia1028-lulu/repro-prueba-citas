package com.novoa.gestioncitas.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "PERFIL_MODULO")
@IdClass(PerfilModuloId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PerfilModulo {

    @Id
    @ManyToOne
    @JoinColumn(name = "ID_PERFIL")
    private Perfil perfil;

    @Id
    @ManyToOne
    @JoinColumn(name = "ID_MODULO")
    private Modulo modulo;
}