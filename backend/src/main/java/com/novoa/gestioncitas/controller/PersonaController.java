package com.novoa.gestioncitas.controller;

import com.novoa.gestioncitas.model.Persona;
import com.novoa.gestioncitas.service.PersonaService;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
@CrossOrigin(origins = "http://localhost:5173") 
public class PersonaController {

    private final PersonaService personaService;

    public PersonaController(PersonaService personaService) {
        this.personaService = personaService;
    }


    @PostMapping
    public Persona crearPersona(@RequestBody Persona persona) {
        return personaService.crearPersona(persona);
    }


    @GetMapping
    public List<Persona> listarPersonas() {
        return personaService.listarPersonas();
    }

    @GetMapping("/paginado")
    public Page<Persona> listarPersonasPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return personaService.listarPersonasPaginado(page, size);
    }

 
    @GetMapping("/{id}")
    public Persona obtenerPorId(@PathVariable Long id) {
        return personaService.obtenerPorId(id);
    }


    @GetMapping("/dni/{dni}")
    public Persona obtenerPorDni(@PathVariable String dni) {
        return personaService.obtenerPorDni(dni);
    }


    @PutMapping("/{id}")
    public Persona actualizarPersona(@PathVariable Long id, @RequestBody Persona persona) {
        return personaService.actualizarPersona(id, persona);
    }


    @DeleteMapping("/{id}")
    public void eliminarPersona(@PathVariable Long id) {
        personaService.eliminarPersona(id);
    }
}
