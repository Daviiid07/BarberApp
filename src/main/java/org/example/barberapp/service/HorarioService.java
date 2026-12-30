package org.example.barberapp.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

import org.example.barberapp.dto.HorarioRequest;
import org.example.barberapp.exception.ConflictoException;
import org.example.barberapp.exception.DatosInvalidosException;
import org.example.barberapp.exception.NoEncontradoException;
import org.example.barberapp.model.FranjaCita;
import org.example.barberapp.model.Horario;
import org.example.barberapp.repository.CitaRepository;
import org.example.barberapp.repository.HorarioRepository;
import org.springframework.stereotype.Service;

@Service
public class HorarioService {

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private static final long ID_INEXISTENTE = -1L;

    private final HorarioRepository horarioRepository;
    private final CitaRepository citaRepository;

    public HorarioService(HorarioRepository horarioRepository, CitaRepository citaRepository) {
        this.horarioRepository = horarioRepository;
        this.citaRepository = citaRepository;
    }

    public List<Horario> listar() {
        return horarioRepository.listar();
    }

    public Horario crear(HorarioRequest request) {
        Horario horario = validar(request);

        if (horarioRepository.existeSolape(horario.getDiaSemana(), horario.getHoraApertura(),
                horario.getHoraCierre(), ID_INEXISTENTE)) {
            throw new ConflictoException("El horario se solapa con otro existente");
        }

        Long id = horarioRepository.guardar(horario.getDiaSemana(), horario.getHoraApertura(),
                horario.getHoraCierre());
        horario.setId(id);
        return horario;
    }

    public Horario modificar(Long id, HorarioRequest request) {
        Horario actual = horarioRepository.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("El horario no existe"));

        Horario horario = validar(request);

        if (horarioRepository.existeSolape(horario.getDiaSemana(), horario.getHoraApertura(),
                horario.getHoraCierre(), id)) {
            throw new ConflictoException("El horario se solapa con otro existente");
        }

        comprobarCitasPendientes(actual, horario);

        int filas = horarioRepository.actualizar(id, horario.getDiaSemana(), horario.getHoraApertura(),
                horario.getHoraCierre());
        if (filas == 0) {
            throw new NoEncontradoException("El horario no existe");
        }

        horario.setId(id);
        return horario;
    }

    public void eliminar(Long id) {
        Horario actual = horarioRepository.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("El horario no existe"));

        comprobarCitasPendientes(actual, null);

        int filas = horarioRepository.eliminar(id);
        if (filas == 0) {
            throw new NoEncontradoException("El horario no existe");
        }
    }

    // 'nuevo' es null cuando el horario se elimina
    private void comprobarCitasPendientes(Horario actual, Horario nuevo) {
        Integer dia = actual.getDiaSemana();

        List<Horario> antes = new ArrayList<>();
        for (Horario h : horarioRepository.listar()) {
            if (h.getDiaSemana().equals(dia)) {
                antes.add(h);
            }
        }

        List<Horario> despues = new ArrayList<>();
        for (Horario h : antes) {
            if (!h.getId().equals(actual.getId())) {
                despues.add(h);
            }
        }
        if (nuevo != null && nuevo.getDiaSemana().equals(dia)) {
            despues.add(nuevo);
        }

        List<FranjaCita> citas = citaRepository.listarFranjasPendientesPorDiaSemana(dia, LocalDate.now());
        for (FranjaCita cita : citas) {
            if (cabeEnAlguno(cita, antes) && !cabeEnAlguno(cita, despues)) {
                throw new ConflictoException("El cambio deja fuera una cita pendiente");
            }
        }
    }

    private boolean cabeEnAlguno(FranjaCita cita, List<Horario> horarios) {
        for (Horario h : horarios) {
            boolean empiezaDentro = !cita.getHoraInicio().isBefore(h.getHoraApertura());
            boolean acabaDentro = !cita.getHoraFin().isAfter(h.getHoraCierre());
            if (empiezaDentro && acabaDentro) {
                return true;
            }
        }
        return false;
    }

    private Horario validar(HorarioRequest request) {
        if (request == null) {
            throw new DatosInvalidosException("Faltan los datos del horario");
        }

        Integer dia = request.getDiaSemana();
        if (dia == null || dia < 1 || dia > 7) {
            throw new DatosInvalidosException("El día de la semana debe estar entre 1 (lunes) y 7 (domingo)");
        }

        LocalTime apertura = parsearHora(request.getHoraApertura(), "apertura");
        LocalTime cierre = parsearHora(request.getHoraCierre(), "cierre");

        if (!cierre.isAfter(apertura)) {
            throw new DatosInvalidosException("La hora de cierre debe ser posterior a la de apertura");
        }

        return new Horario(null, dia, apertura, cierre);
    }

    private LocalTime parsearHora(String valor, String nombre) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatosInvalidosException("La hora de " + nombre + " es obligatoria");
        }
        try {
            return LocalTime.parse(valor.trim(), FORMATO_HORA);
        } catch (DateTimeParseException e) {
            throw new DatosInvalidosException("La hora de " + nombre + " debe tener el formato HH:mm");
        }
    }
}