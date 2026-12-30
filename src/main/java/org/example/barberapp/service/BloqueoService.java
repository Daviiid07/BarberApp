package org.example.barberapp.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

import org.example.barberapp.dto.BloqueoRequest;
import org.example.barberapp.exception.ConflictoException;
import org.example.barberapp.exception.DatosInvalidosException;
import org.example.barberapp.exception.NoEncontradoException;
import org.example.barberapp.model.Bloqueo;
import org.example.barberapp.repository.BloqueoRepository;
import org.example.barberapp.repository.CitaRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class BloqueoService {

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private static final int MOTIVO_MAX = 255;

    private final BloqueoRepository bloqueoRepository;
    private final CitaRepository citaRepository;

    public BloqueoService(BloqueoRepository bloqueoRepository, CitaRepository citaRepository) {
        this.bloqueoRepository = bloqueoRepository;
        this.citaRepository = citaRepository;
    }

    public List<Bloqueo> listar() {
        return bloqueoRepository.listar();
    }

    public Bloqueo crear(BloqueoRequest request) {
        Bloqueo bloqueo = validar(request);

        comprobarCitasPendientes(bloqueo);

        Long id;
        try {
            id = bloqueoRepository.guardar(bloqueo.getFecha(), bloqueo.getHoraInicio(),
                    bloqueo.getHoraFin(), bloqueo.getMotivo());
        } catch (DuplicateKeyException e) {
            throw new ConflictoException("Ya existe un bloqueo en esa franja");
        }

        bloqueo.setId(id);
        return bloqueo;
    }

    public Bloqueo modificar(Long id, BloqueoRequest request) {
        bloqueoRepository.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("El bloqueo no existe"));

        Bloqueo bloqueo = validar(request);

        comprobarCitasPendientes(bloqueo);

        int filas;
        try {
            filas = bloqueoRepository.actualizar(id, bloqueo.getFecha(), bloqueo.getHoraInicio(),
                    bloqueo.getHoraFin(), bloqueo.getMotivo());
        } catch (DuplicateKeyException e) {
            throw new ConflictoException("Ya existe un bloqueo en esa franja");
        }
        if (filas == 0) {
            throw new NoEncontradoException("El bloqueo no existe");
        }

        bloqueo.setId(id);
        return bloqueo;
    }

    public void eliminar(Long id) {
        bloqueoRepository.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("El bloqueo no existe"));

        int filas = bloqueoRepository.eliminar(id);
        if (filas == 0) {
            throw new NoEncontradoException("El bloqueo no existe");
        }
    }

    private void comprobarCitasPendientes(Bloqueo bloqueo) {
        if (citaRepository.existeCitaPendienteSolapada(
                bloqueo.getFecha(), bloqueo.getHoraInicio(), bloqueo.getHoraFin())) {
            throw new ConflictoException("El bloqueo afecta a una cita pendiente");
        }
    }

    private Bloqueo validar(BloqueoRequest request) {
        if (request == null) {
            throw new DatosInvalidosException("Faltan los datos del bloqueo");
        }

        LocalDate fecha = parsearFecha(request.getFecha());
        if (fecha.isBefore(LocalDate.now())) {
            throw new DatosInvalidosException("La fecha del bloqueo no puede ser anterior a hoy");
        }

        LocalTime inicio = parsearHora(request.getHoraInicio(), "inicio");
        LocalTime fin = parsearHora(request.getHoraFin(), "fin");

        if (!fin.isAfter(inicio)) {
            throw new DatosInvalidosException("La hora de fin debe ser posterior a la de inicio");
        }

        String motivo = request.getMotivo() == null ? "" : request.getMotivo().trim();
        if (motivo.length() > MOTIVO_MAX) {
            throw new DatosInvalidosException("El motivo no puede superar " + MOTIVO_MAX + " caracteres");
        }
        if (motivo.isEmpty()) {
            motivo = null;
        }

        return new Bloqueo(null, fecha, inicio, fin, motivo);
    }

    private LocalDate parsearFecha(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatosInvalidosException("La fecha es obligatoria");
        }
        try {
            return LocalDate.parse(valor.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new DatosInvalidosException("La fecha debe tener el formato yyyy-MM-dd");
        }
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