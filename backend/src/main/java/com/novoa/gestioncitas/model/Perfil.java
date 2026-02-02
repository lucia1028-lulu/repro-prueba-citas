package com.novoa.gestioncitas.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "PERFIL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "perfil_seq")
    @SequenceGenerator(name = "perfil_seq", sequenceName = "ISEQ$$_75787", allocationSize = 1)
    @Column(name = "ID_PERFIL")
    private Long idPerfil;

    @Column(name = "NOMBRE_PERFIL", nullable = false, length = 50)
    private String nombrePerfil;

    @Column(name = "DESCRIPCION", length = 150)
    private String descripcion;

    @Column(name = "ESTADO")
    private Long estado; // Cambié de Boolean a Long porque en Oracle es NUMBER(22)

    public Perfil(String nombrePerfil, String descripcion) {
        this.nombrePerfil = nombrePerfil;
        this.descripcion = descripcion;
        this.estado = 1L; // 1 = activo, 0 = inactivo
    }
}