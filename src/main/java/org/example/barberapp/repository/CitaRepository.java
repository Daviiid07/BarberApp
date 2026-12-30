package org.example.barberapp.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.example.barberapp.model.FranjaCita;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class CitaRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<FranjaCita> franjaMapper = (rs, rowNum) -> new FranjaCita(
            rs.getObject("hora_inicio", LocalTime.class),
            rs.getObject("hora_fin", LocalTime.class)
    );

    public CitaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existeCitaPendienteSolapada(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        String sql = """
                SELECT COUNT(*)
                FROM cita
                WHERE fecha = ?
                  AND estado = 'PENDIENTE'
                  AND hora_inicio < ?
                  AND hora_fin > ?
                """;
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, fecha, horaFin, horaInicio);
        return total != null && total > 0;
    }

    public List<FranjaCita> listarFranjasPendientesPorDiaSemana(Integer diaSemana, LocalDate desde) {
        String sql = """
                SELECT hora_inicio, hora_fin
                FROM cita
                WHERE estado = 'PENDIENTE'
                  AND fecha >= ?
                  AND WEEKDAY(fecha) + 1 = ?
                """;
        return jdbcTemplate.query(sql, franjaMapper, desde, diaSemana);
    }
}