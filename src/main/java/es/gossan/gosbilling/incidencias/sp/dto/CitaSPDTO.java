package es.gossan.gosbilling.incidencias.sp.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class CitaSPDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -8803793603117178958L;

    private Date fecha;
    private String hora;
    private String duracion;
    private String horaInicio;
    private String horaFin;

    public CitaSPDTO() {
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getDuracion() {
        return duracion;
    }

    public void setDuracion(String duracion) {
        this.duracion = duracion;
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

}
