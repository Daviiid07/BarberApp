package org.example.barberapp.model;

import java.time.LocalTime;

public class FranjaCita {
    private final LocalTime horaInicio;
    private final LocalTime horaFin;

    public FranjaCita(LocalTime horaInicio, LocalTime horaFin) {
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }
}