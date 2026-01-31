package com.novoa.gestioncitas.model;

import jakarta.persistence.*;

@Entity
@Table(name = "cliente_persona")
public class ClientePersona {

    @Id
    @Column(name = "id_cliente")
    private Long idCliente;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    public ClientePersona() {}

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Persona getPersona() {
        return persona;
    }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }
}
