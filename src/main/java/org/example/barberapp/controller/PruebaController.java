package org.example.barberapp.controller;

import org.example.barberapp.model.Usuario;
import org.example.barberapp.repository.PruebaRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class PruebaController {
    private final PruebaRepository pruebaRepository;

    public PruebaController(PruebaRepository pruebaRepository){
        this.pruebaRepository = pruebaRepository;
    }

    @GetMapping("/prueba")
    public String prueba() {
        return "Conexión con BarberApp correcta";
    }

    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios(){
        return pruebaRepository.listarUsuarios();
    }
}
