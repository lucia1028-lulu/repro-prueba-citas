package com.novoa.gestioncitas.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "PERSONA")
@Getter
@Setter
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "persona_seq")
    @SequenceGenerator(name = "persona_seq", sequenceName = "ISEQ$$_75796", allocationSize = 1)
    @Column(name = "ID_PERSONA")
    private Long idPersona;

    @Column(name = "NOMBRE", nullable = false, length = 80)
    private String nombre;

    @Column(name = "APELLIDOS", nullable = false, length = 120)
    private String apellidos;

    @Column(name = "DNI", nullable = false, length = 15)
    private String dni;

    @Column(name = "TELEFONO", length = 20)
    private String telefono;

    @Column(name = "CORREO", nullable = false, length = 120)
    private String correo;
}