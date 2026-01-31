package com.novoa.gestioncitas.service;

import com.novoa.gestioncitas.model.Persona;
import com.novoa.gestioncitas.repository.PersonaRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class PersonaService {

    private final PersonaRepository personaRepository;

    public PersonaService(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    public Persona crearPersona(Persona persona) {
        if (personaRepository.existsByDni(persona.getDni())) {
            throw new RuntimeException("DNI ya registrado");
        }
        if (personaRepository.existsByCorreo(persona.getCorreo())) {
            throw new RuntimeException("Correo ya registrado");
        }
        return personaRepository.save(persona);
    }


    public List<Persona> listarPersonas() {
        return personaRepository.findAll();
    }
    // 🔹 CON PAGINACIÓN
    public Page<Persona> listarPersonasPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return personaRepository.findAll(pageable);
    }

    public Persona obtenerPorId(Long id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada"));
    }


    public Persona obtenerPorDni(String dni) {
        return personaRepository.findByDni(dni)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada"));
    }

    public Persona actualizarPersona(Long id, Persona personaDetalles) {
        Persona persona = obtenerPorId(id);

        if (!persona.getDni().equals(personaDetalles.getDni()) &&
            personaRepository.existsByDni(personaDetalles.getDni())) {
            throw new RuntimeException("DNI ya registrado");
        }
        if (!persona.getCorreo().equals(personaDetalles.getCorreo()) &&
            personaRepository.existsByCorreo(personaDetalles.getCorreo())) {
            throw new RuntimeException("Correo ya registrado");
        }

        persona.setNombre(personaDetalles.getNombre());
        persona.setApellidos(personaDetalles.getApellidos());
        persona.setDni(personaDetalles.getDni());
        persona.setTelefono(personaDetalles.getTelefono());
        persona.setCorreo(personaDetalles.getCorreo());

        return personaRepository.save(persona);
    }


    public void eliminarPersona(Long id) {
        Persona persona = obtenerPorId(id);
        personaRepository.delete(persona);
    }
}
