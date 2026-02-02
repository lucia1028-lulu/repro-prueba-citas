package com.novoa.gestioncitas.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "CLIENTE")
@Getter
@Setter
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cliente_seq")
    @SequenceGenerator(name = "cliente_seq", sequenceName = "ISEQ$$_75791", allocationSize = 1)
    @Column(name = "ID_CLIENTE")
    private Long idCliente;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO_CLIENTE", length = 10)
    private TipoCliente tipoCliente;

    @Column(name = "ESTADO")
    private Long estado;

    @Column(name = "FECHA_REGISTRO")
    private LocalDateTime fechaRegistro;

    @OneToOne(mappedBy = "cliente", cascade = CascadeType.ALL)
    private ClienteEmpresa clienteEmpresa;

    @OneToOne(mappedBy = "cliente", cascade = CascadeType.ALL)
    private ClientePersona clientePersona;
}