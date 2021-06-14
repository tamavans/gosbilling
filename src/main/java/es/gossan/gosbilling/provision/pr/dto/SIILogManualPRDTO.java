package es.gossan.gosbilling.provision.pr.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class SIILogManualPRDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1372487390784534618L;

    private String fichero;
    private Date fecIntro;
    private String user;
    private Integer indTipo;
    private Integer indEjercicio;
    private Integer indPeriodo;
    private String nombreFichero;
    private Integer status;
    private Long numSerie;
    private Long codOrigen;

    private Date fecMax;
    private Date fecMin;

    public SIILogManualPRDTO() {
    }

    public SIILogManualPRDTO(Long id) {
        setId(id);
    }

    public String getFichero() {
        return fichero;
    }

    public void setFichero(String fichero) {
        this.fichero = fichero;
    }

    public Date getFecIntro() {
        return fecIntro;
    }

    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Date getFecMax() {
        return fecMax;
    }

    public void setFecMax(Date fecMax) {
        this.fecMax = fecMax;
    }

    public Date getFecMin() {
        return fecMin;
    }

    public void setFecMin(Date fecMin) {
        this.fecMin = fecMin;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

    public Integer getIndEjercicio() {
        return indEjercicio;
    }

    public void setIndEjercicio(Integer indEjercicio) {
        this.indEjercicio = indEjercicio;
    }

    public Integer getIndPeriodo() {
        return indPeriodo;
    }

    public void setIndPeriodo(Integer indPeriodo) {
        this.indPeriodo = indPeriodo;
    }

    public String getNombreFichero() {
        return nombreFichero;
    }

    public void setNombreFichero(String nombreFichero) {
        this.nombreFichero = nombreFichero;
    }

    public Long getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(Long numSerie) {
        this.numSerie = numSerie;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getCodOrigen() {
        return codOrigen;
    }

    public void setCodOrigen(Long codOrigen) {
        this.codOrigen = codOrigen;
    }

}
