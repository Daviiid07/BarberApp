package org.example.barberapp.dto;

public class HorarioRequest {
    private Integer diaSemana;
    private String horaApertura;
    private String horaCierre;

    public HorarioRequest(){}

    public HorarioRequest(Integer diaSemana, String horaApertura, String horaCierre){
        setDiaSemana(diaSemana);
        setHoraApertura(horaApertura);
        setHoraCierre(horaCierre);
    }

    public Integer getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(Integer diaSemana) {
        this.diaSemana = diaSemana;
    }

    public String getHoraApertura() {
        return horaApertura;
    }

    public void setHoraApertura(String horaApertura) {
        this.horaApertura = horaApertura;
    }

    public String getHoraCierre() {
        return horaCierre;
    }

    public void setHoraCierre(String horaCierre) {
        this.horaCierre = horaCierre;
    }
}
