package org.example.barberapp.repository;

import org.example.barberapp.model.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PruebaRepository {
    private final JdbcTemplate jdbcTemplate;

    public PruebaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Usuario> listarUsuarios() {
        String sql = "SELECT id, nombre, apellidos, email, telefono, rol FROM usuario";

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Usuario(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellidos"),
                        rs.getString("email"),
                        rs.getString("telefono"),
                        rs.getString("rol")
                )
        );
    }
}
