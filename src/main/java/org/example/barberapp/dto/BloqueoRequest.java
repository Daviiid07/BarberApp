package org.example.barberapp.dto;

public class BloqueoRequest {
    private String fecha;
    private String horaInicio;
    private String horaFin;
    private String motivo;

    public BloqueoRequest(){}

    public BloqueoRequest(String fecha, String horaInicio, String horaFin, String motivo){
        setFecha(fecha);
        setHoraInicio(horaInicio);
        setHoraFin(horaFin);
        setMotivo(motivo);
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
