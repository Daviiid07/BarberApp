package org.example.barberapp.repository;

import org.example.barberapp.model.Rol;
import org.example.barberapp.model.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepository {
    private final JdbcTemplate jdbcTemplate;

    public UsuarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        String sql = """
                    SELECT id, nombre, apellidos, email, telefono, contrasena, rol
                    FROM usuario
                    WHERE email = ?
                    """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Usuario(
                        rs.getLong("id"),
                        rs.getString("nombre"),
                        rs.getString("apellidos"),
                        rs.getString("email"),
                        rs.getString("telefono"),
                        rs.getString("contrasena"),
                        Rol.valueOf(rs.getString("rol"))
                ), email
        ).stream().findFirst();
    }

    public Long guardar(Usuario usuario) {
        String sql = """
                INSERT INTO usuario (nombre, apellidos, email, telefono, contrasena, rol)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellidos());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getTelefono());
            ps.setString(5, usuario.getContrasena());
            ps.setString(6, usuario.getRol().name());

            return ps;
        }, keyHolder);

        return keyHolder.getKey().longValue();
    }
}

