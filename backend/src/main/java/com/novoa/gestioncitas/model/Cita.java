package com.novoa.gestioncitas.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "CITA")
@Getter
@Setter
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cita_seq")
    @SequenceGenerator(name = "cita_seq", sequenceName = "ISEQ$$_75814", allocationSize = 1)
    @Column(name = "ID_CITA")
    private Long idCita;

    @Column(name = "FECHA")
    private LocalDate fecha;

    @Column(name = "HORA")
    private LocalTime hora;

    @Column(name = "MOTIVO", length = 255)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", length = 15)
    private EstadoCita estado = EstadoCita.PENDIENTE;

    @ManyToOne
    @JoinColumn(name = "ID_CLIENTE", nullable = false)
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "ID_ABOGADO", nullable = false)
    private Usuario abogado;
}