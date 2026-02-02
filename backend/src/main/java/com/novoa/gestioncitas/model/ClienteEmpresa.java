package com.novoa.gestioncitas.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "CLIENTE_EMPRESA")
@Getter
@Setter
public class ClienteEmpresa {

    @Id
    @Column(name = "ID_CLIENTE")
    private Long idCliente;

    @OneToOne
    @MapsId
    @JoinColumn(name = "ID_CLIENTE")
    private Cliente cliente;

    @Column(name = "RAZON_SOCIAL", nullable = false, length = 150)
    private String razonSocial;

    @Column(name = "RUC", nullable = false, unique = true, length = 20)
    private String ruc;

    @Column(name = "TELEFONO", length = 20)
    private String telefono;

    @Column(name = "CORREO", length = 120)
    private String correo;

    @Column(name = "DIRECCION", length = 200)
    private String direccion;
}