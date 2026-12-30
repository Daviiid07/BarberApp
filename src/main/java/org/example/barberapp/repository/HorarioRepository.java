package org.example.barberapp.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.example.barberapp.model.Horario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class HorarioRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Horario> horarioMapper = (rs, rowNum) -> new Horario(
            rs.getLong("id"),
            rs.getInt("dia_semana"),
            rs.getObject("hora_apertura", LocalTime.class),
            rs.getObject("hora_cierre", LocalTime.class)
    );

    public HorarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Horario> listar() {
        String sql = """
                SELECT id, dia_semana, hora_apertura, hora_cierre
                FROM horario
                ORDER BY dia_semana, hora_apertura
                """;
        return jdbcTemplate.query(sql, horarioMapper);
    }

    public Optional<Horario> buscarPorId(Long id) {
        String sql = """
                SELECT id, dia_semana, hora_apertura, hora_cierre
                FROM horario
                WHERE id = ?
                """;
        return jdbcTemplate.query(sql, horarioMapper, id).stream().findFirst();
    }

    public Long guardar(Integer diaSemana, LocalTime horaApertura, LocalTime horaCierre) {
        String sql = """
                INSERT INTO horario (dia_semana, hora_apertura, hora_cierre)
                VALUES (?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, diaSemana);
            ps.setObject(2, horaApertura);
            ps.setObject(3, horaCierre);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    public int actualizar(Long id, Integer diaSemana, LocalTime horaApertura, LocalTime horaCierre) {
        String sql = """
                UPDATE horario
                SET dia_semana = ?, hora_apertura = ?, hora_cierre = ?
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql, diaSemana, horaApertura, horaCierre, id);
    }

    public int eliminar(Long id) {
        String sql = "DELETE FROM horario WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public boolean existeSolape(Integer diaSemana, LocalTime horaApertura, LocalTime horaCierre, Long idExcluido) {
        String sql = """
                SELECT COUNT(*)
                FROM horario
                WHERE dia_semana = ?
                  AND hora_apertura < ?
                  AND hora_cierre > ?
                  AND id <> ?
                """;
        Integer total = jdbcTemplate.queryForObject(
                sql, Integer.class, diaSemana, horaCierre, horaApertura, idExcluido);
        return total != null && total > 0;
    }
}