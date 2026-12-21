package org.example.barberapp.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

import org.example.barberapp.dto.LoginRequest;
import org.example.barberapp.dto.RegistroRequest;
import org.example.barberapp.exception.CredencialesInvalidasException;
import org.example.barberapp.exception.DatosInvalidosException;
import org.example.barberapp.exception.EmailDuplicadoException;
import org.example.barberapp.model.Rol;
import org.example.barberapp.model.Usuario;
import org.example.barberapp.repository.UsuarioRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    // Ajusta estos límites a las columnas de schema.sql
    private static final int NOMBRE_MAX = 50;
    private static final int APELLIDOS_MAX = 100;
    private static final int EMAIL_MAX = 150;
    private static final int TELEFONO_MAX = 20;
    private static final int CONTRASENA_MIN = 8;
    private static final int CONTRASENA_MAX_BYTES = 72;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private static final String MENSAJE_CREDENCIALES = "Email o contraseña incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Long registrar(RegistroRequest request) {
        if (request == null) {
            throw new DatosInvalidosException("Faltan los datos del registro");
        }

        // a) normalizar
        String nombre = normalizar(request.getNombre());
        String apellidos = normalizar(request.getApellidos());
        String email = normalizar(request.getEmail()).toLowerCase(Locale.ROOT);
        String telefono = normalizar(request.getTelefono());
        String contrasena = request.getContrasena() == null ? "" : request.getContrasena();

        // b) validar
        if (nombre.isEmpty() || nombre.length() > NOMBRE_MAX) {
            throw new DatosInvalidosException("El nombre es obligatorio y no puede superar " + NOMBRE_MAX + " caracteres");
        }
        if (apellidos.isEmpty() || apellidos.length() > APELLIDOS_MAX) {
            throw new DatosInvalidosException("Los apellidos son obligatorios y no pueden superar " + APELLIDOS_MAX + " caracteres");
        }
        if (email.length() > EMAIL_MAX || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new DatosInvalidosException("El email no es válido");
        }
        if (telefono.isEmpty() || telefono.length() > TELEFONO_MAX) {
            throw new DatosInvalidosException("El teléfono es obligatorio y no puede superar " + TELEFONO_MAX + " caracteres");
        }
        if (contrasena.length() < CONTRASENA_MIN) {
            throw new DatosInvalidosException("La contraseña debe tener al menos " + CONTRASENA_MIN + " caracteres");
        }
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > CONTRASENA_MAX_BYTES) {
            throw new DatosInvalidosException("La contraseña es demasiado larga");
        }

        // c) comprobar email duplicado
        if (usuarioRepository.buscarPorEmail(email).isPresent()) {
            throw new EmailDuplicadoException("El email ya está registrado");
        }

        // d) crear el usuario con el hash y el rol CLIENTE
        Usuario usuario = new Usuario(
                null,
                nombre,
                apellidos,
                email,
                telefono,
                passwordEncoder.encode(contrasena),
                Rol.CLIENTE
        );

        // e) guardar y f) capturar duplicado por concurrencia
        try {
            return usuarioRepository.guardar(usuario);
        } catch (DuplicateKeyException e) {
            throw new EmailDuplicadoException("El email ya está registrado");
        }
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public Usuario autenticar(LoginRequest request) {
        if (request == null) {
            throw new CredencialesInvalidasException(MENSAJE_CREDENCIALES);
        }

        // a) normalizar
        String email = normalizar(request.getEmail()).toLowerCase(Locale.ROOT);
        String contrasena = request.getContrasena() == null ? "" : request.getContrasena();

        if (email.isEmpty() || contrasena.isEmpty()
                || contrasena.getBytes(StandardCharsets.UTF_8).length > CONTRASENA_MAX_BYTES) {
            throw new CredencialesInvalidasException(MENSAJE_CREDENCIALES);
        }

        // b) buscar al usuario
        Usuario usuario = usuarioRepository.buscarPorEmail(email)
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE_CREDENCIALES));

        // c) comparar la contraseña con el hash
        if (!passwordEncoder.matches(contrasena, usuario.getContrasena())) {
            throw new CredencialesInvalidasException(MENSAJE_CREDENCIALES);
        }

        // e) todo correcto
        return usuario;
    }
}