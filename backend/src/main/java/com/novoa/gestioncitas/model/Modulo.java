package com.novoa.gestioncitas.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "MODULO")
@Getter
@Setter
public class Modulo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "modulo_seq")
    @SequenceGenerator(name = "modulo_seq", sequenceName = "ISEQ$$_75799", allocationSize = 1)
    @Column(name = "ID_MODULO")
    private Long idModulo;

    @Column(name = "NOMBRE_MODULO", nullable = false, length = 50)
    private String nombreModulo;

    @Column(name = "RUTA", length = 100)
    private String ruta;

    @Column(name = "ICONO", length = 50)
    private String icono;
}