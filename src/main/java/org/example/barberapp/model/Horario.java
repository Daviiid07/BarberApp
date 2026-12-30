package org.example.barberapp.model;


import java.time.LocalTime;

public class Horario {
    private Long id;
    private Integer diaSemana;
    private LocalTime horaApertura;
    private LocalTime horaCierre;

    public Horario(Long id, Integer diaSemana, LocalTime horaApertura, LocalTime horaCierre){
        setId(id);
        setDiaSemana(diaSemana);
        setHoraApertura(horaApertura);
        setHoraCierre(horaCierre);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(Integer diaSemana) {
        this.diaSemana = diaSemana;
    }

    public LocalTime getHoraApertura() {
        return horaApertura;
    }

    public void setHoraApertura(LocalTime horaApertura) {
        this.horaApertura = horaApertura;
    }

    public LocalTime getHoraCierre() {
        return horaCierre;
    }

    public void setHoraCierre(LocalTime horaCierre) {
        this.horaCierre = horaCierre;
    }
}
