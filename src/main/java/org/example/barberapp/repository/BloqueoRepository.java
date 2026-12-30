package org.example.barberapp.repository;

import org.example.barberapp.model.Bloqueo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public class BloqueoRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Bloqueo> bloqueoMapper = (rs, rowNum) -> new Bloqueo(
            rs.getLong("id"),
            rs.getObject("fecha", LocalDate.class),
            rs.getObject("hora_inicio", LocalTime.class),
            rs.getObject("hora_fin", LocalTime.class),
            rs.getString("motivo")
    );

    public BloqueoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Bloqueo> listar() {
        String sql = """
                SELECT id, fecha, hora_inicio, hora_fin, motivo
                FROM bloqueo
                ORDER BY fecha, hora_inicio
                """;
        return jdbcTemplate.query(sql, bloqueoMapper);
    }

    public Optional<Bloqueo> buscarPorId(Long id) {
        String sql = """
                SELECT id, fecha, hora_inicio, hora_fin, motivo
                FROM bloqueo
                WHERE id = ?
                """;
        return jdbcTemplate.query(sql, bloqueoMapper, id).stream().findFirst();
    }

    public Long guardar(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo) {
        String sql = """
                INSERT INTO bloqueo (fecha, hora_inicio, hora_fin, motivo)
                VALUES (?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setObject(1, fecha);
            ps.setObject(2, horaInicio);
            ps.setObject(3, horaFin);
            ps.setString(4, motivo);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    public int actualizar(Long id, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo) {
        String sql = """
                UPDATE bloqueo
                SET fecha = ?, hora_inicio = ?, hora_fin = ?, motivo = ?
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql, fecha, horaInicio, horaFin, motivo, id);
    }

    public int eliminar(Long id) {
        String sql = "DELETE FROM bloqueo WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}