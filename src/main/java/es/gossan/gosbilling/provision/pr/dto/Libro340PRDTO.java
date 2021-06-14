package es.gossan.gosbilling.provision.pr.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

/**
 * Libro de IVA, al principio destinado al 340 pero reutilizado para SII
 * 
 * @author jmsanchez
 *
 */
public class Libro340PRDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5332993848275172838L;

    private Integer ejercicio;
    private Integer periodo;
    // Número secuencial consecutivo para cada presentación, comenzando por el 0001
    private Integer secuencial;
    private String ficheroGenerado;
    private String ficheroImportado;
    private Date fecha;
    private String usuario;

    public Libro340PRDTO() {
    }

    public Libro340PRDTO(Integer ejercicio, Integer periodo) {
        this.ejercicio = ejercicio;
        this.periodo = periodo;
    }

    public Integer getEjercicio() {
        return ejercicio;
    }

    public void setEjercicio(Integer ejercicio) {
        this.ejercicio = ejercicio;
    }

    public Integer getPeriodo() {
        return periodo;
    }

    public void setPeriodo(Integer periodo) {
        this.periodo = periodo;
    }

    public Integer getSecuencial() {
        return secuencial;
    }

    public void setSecuencial(Integer secuencial) {
        this.secuencial = secuencial;
    }

    public String getFicheroGenerado() {
        return ficheroGenerado;
    }

    public void setFicheroGenerado(String ficheroGenerado) {
        this.ficheroGenerado = ficheroGenerado;
    }

    public String getFicheroImportado() {
        return ficheroImportado;
    }

    public void setFicheroImportado(String ficheroImportado) {
        this.ficheroImportado = ficheroImportado;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

}