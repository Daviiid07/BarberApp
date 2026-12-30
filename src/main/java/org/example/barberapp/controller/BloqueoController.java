package org.example.barberapp.controller;

import java.util.List;

import org.example.barberapp.dto.BloqueoRequest;
import org.example.barberapp.exception.ConflictoException;
import org.example.barberapp.exception.DatosInvalidosException;
import org.example.barberapp.exception.NoEncontradoException;
import org.example.barberapp.model.Bloqueo;
import org.example.barberapp.service.BloqueoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/bloqueos")
public class BloqueoController {

    private final BloqueoService bloqueoService;

    public BloqueoController(BloqueoService bloqueoService) {
        this.bloqueoService = bloqueoService;
    }

    @GetMapping
    public List<Bloqueo> listar() {
        return bloqueoService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Bloqueo crear(@RequestBody BloqueoRequest request) {
        try {
            return bloqueoService.crear(request);
        } catch (DatosInvalidosException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (ConflictoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Bloqueo modificar(@PathVariable Long id, @RequestBody BloqueoRequest request) {
        try {
            return bloqueoService.modificar(id, request);
        } catch (NoEncontradoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (DatosInvalidosException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (ConflictoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public String eliminar(@PathVariable Long id) {
        try {
            bloqueoService.eliminar(id);
        } catch (NoEncontradoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "Bloqueo eliminado";
    }
}