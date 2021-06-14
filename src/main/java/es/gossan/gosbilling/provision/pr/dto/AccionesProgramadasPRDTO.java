package es.gossan.gosbilling.provision.pr.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class AccionesProgramadasPRDTO extends BasicDTO {
    /**
     * 
     */
    private static final long serialVersionUID = -7618967670142981081L;

    // id
    private Integer indAccion;
    private Date fecIntro;
    private Date fecEjecucion;
    private String txtRequest;
    private String txtResponse;
    private Integer indError;
    private Integer codProvision;
    private Integer indAjuste; // lo utilizamos para marca insert de ajustes realizados por el sistema.
    private Boolean filtrarNoEjecutada;

    public AccionesProgramadasPRDTO() {
    }

    public boolean ejecutada() {
        return indError != null;
    }

    public Integer getIndAccion() {
        return indAccion;
    }

    public void setIndAccion(Integer indAccion) {
        this.indAccion = indAccion;
    }

    public Date getFecIntro() {
        return fecIntro;
    }

    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    public Date getFecEjecucion() {
        return fecEjecucion;
    }

    public void setFecEjecucion(Date fecEjecucion) {
        this.fecEjecucion = fecEjecucion;
    }

    public String getTxtRequest() {
        return txtRequest;
    }

    public void setTxtRequest(String txtRequest) {
        this.txtRequest = txtRequest;
    }

    public String getTxtResponse() {
        return txtResponse;
    }

    public void setTxtResponse(String txtResponse) {
        this.txtResponse = txtResponse;
    }

    public Integer getIndError() {
        return indError;
    }

    public void setIndError(Integer indError) {
        this.indError = indError;
    }

    public Integer getIndAjuste() {
        return indAjuste;
    }

    public void setIndAjuste(Integer indAjuste) {
        this.indAjuste = indAjuste;
    }

    public Integer getCodProvision() {
        return codProvision;
    }

    public void setCodProvision(Integer codProvision) {
        this.codProvision = codProvision;
    }

    public Boolean getFiltrarNoEjecutada() {
        return filtrarNoEjecutada;
    }

    public void setFiltrarNoEjecutada(Boolean filtrarNoEjecutada) {
        this.filtrarNoEjecutada = filtrarNoEjecutada;
    }

}