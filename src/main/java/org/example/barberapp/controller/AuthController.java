package org.example.barberapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.barberapp.dto.LoginRequest;
import org.example.barberapp.dto.RegistroRequest;
import org.example.barberapp.exception.CredencialesInvalidasException;
import org.example.barberapp.exception.DatosInvalidosException;
import org.example.barberapp.exception.EmailDuplicadoException;
import org.example.barberapp.model.Usuario;
import org.example.barberapp.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private UsuarioService usuarioService;

    public AuthController(UsuarioService us){
        this.usuarioService = us;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public String registro(@RequestBody RegistroRequest request) {
        try {
            usuarioService.registrar(request);
        } catch (DatosInvalidosException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (EmailDuplicadoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }

        return "Registro correcto";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest loginRequest, HttpServletRequest httpRequest) {
        Usuario usuario;
        try {
            usuario = usuarioService.autenticar(loginRequest);
        } catch (CredencialesInvalidasException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }

        HttpSession session = httpRequest.getSession();
        httpRequest.changeSessionId();
        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("rol", usuario.getRol().name());

        return "Login correcto";
    }
}
