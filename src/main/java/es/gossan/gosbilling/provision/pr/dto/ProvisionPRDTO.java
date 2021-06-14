package es.gossan.gosbilling.provision.pr.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class ProvisionPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -3174132538932181851L;

    // id --> COD_PROVISION NUMBER(10,0)
    private Integer boolProvision; // BOOL_PROVISION NUMBER(1,0)
    private Integer indAccion; // IND_ACCION NUMBER(2,0)
    private Long codAbonado; // COD_ABONADO NUMBER(10,0)
    private Date fecProvision; // FEC_PROVISION DATE
    private String txtEstadoProvision; // TXT_ESTADO_PROVISION VARCHAR2(500 CHAR)
    private Long codServicio; // COD_SERVICIO NUMBER(10,0)
    private String txtParametros; // TXT_PARAMETROS VARCHAR2(100 CHAR)

    private Long indEjecucion; // indica si hay datos en la tabla pr_ejecucion

    public ProvisionPRDTO() {
    }

    public ProvisionPRDTO setProvisionPRDTOObjet(Long codAbonado) {
        this.codAbonado = codAbonado;
        return this;
    }

    /**
     * @return the boolProvision
     */
    public final Integer getBoolProvision() {
        return boolProvision;
    }

    /**
     * @param boolProvision
     *            the boolProvision to set
     */
    public final void setBoolProvision(Integer boolProvision) {
        this.boolProvision = boolProvision;
    }

    /**
     * @return the indAccion
     */
    public final Integer getIndAccion() {
        return indAccion;
    }

    /**
     * @param indAccion
     *            the indAccion to set
     */
    public final void setIndAccion(Integer indAccion) {
        this.indAccion = indAccion;
    }

    /**
     * @return the codAbonado
     */
    public final Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public final void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the fecProvision
     */
    public final Date getFecProvision() {
        return fecProvision;
    }

    /**
     * @param fecProvision
     *            the fecProvision to set
     */
    public final void setFecProvision(Date fecProvision) {
        this.fecProvision = fecProvision;
    }

    /**
     * @return the txtEstadoProvision
     */
    public final String getTxtEstadoProvision() {
        return txtEstadoProvision;
    }

    /**
     * @param txtEstadoProvision
     *            the txtEstadoProvision to set
     */
    public final void setTxtEstadoProvision(String txtEstadoProvision) {
        this.txtEstadoProvision = txtEstadoProvision;
    }

    /**
     * @return the codServicio
     */
    public final Long getCodServicio() {
        return codServicio;
    }

    /**
     * @param codServicio
     *            the codServicio to set
     */
    public final void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    /**
     * @return the txtParametros
     */
    public final String getTxtParametros() {
        return txtParametros;
    }

    /**
     * @param txtParametros
     *            the txtParametros to set
     */
    public final void setTxtParametros(String txtParametros) {
        this.txtParametros = txtParametros;
    }

    /**
     * @return the indEjecucion
     */
    public final Long getIndEjecucion() {
        return indEjecucion;
    }

    /**
     * @param indEjecucion
     *            the indEjecucion to set
     */
    public final void setIndEjecucion(Long indEjecucion) {
        this.indEjecucion = indEjecucion;
    }

}