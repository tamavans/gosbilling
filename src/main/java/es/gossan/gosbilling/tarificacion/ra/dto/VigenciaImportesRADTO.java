package es.gossan.gosbilling.tarificacion.ra.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class VigenciaImportesRADTO extends BasicDTO {

    /**
     * serial uid
     * 
     */
    private static final long serialVersionUID = -8838196409592093228L;

    private String codPlanTarif; // VARCHAR2(3 BYTE) Codigo del Patron Tarifario
    private Long codProducto; //
    private Long codTipLlamada; // Tipo de llamada
    private Integer codVigencia; // Codigo de Efectividad para Importes
    private Date fecVigencia; // Fecha de Vigencia

    public VigenciaImportesRADTO() {
    }

    /**
     * @return the codPlanTarif
     */
    public String getCodPlanTarif() {
        return codPlanTarif;
    }

    /**
     * @param codPlanTarif
     *            the codPlanTarif to set
     */
    public void setCodPlanTarif(String codPlanTarif) {
        this.codPlanTarif = codPlanTarif;
    }

    /**
     * @return the codProducto
     */
    public Long getCodProducto() {
        return codProducto;
    }

    /**
     * @param codProducto
     *            the codProducto to set
     */
    public void setCodProducto(Long codProducto) {
        this.codProducto = codProducto;
    }

    /**
     * @return the codTipLlamada
     */
    public Long getCodTipLlamada() {
        return codTipLlamada;
    }

    /**
     * @param codTipLlamada
     *            the codTipLlamada to set
     */
    public void setCodTipLlamada(Long codTipLlamada) {
        this.codTipLlamada = codTipLlamada;
    }

    /**
     * @return the codVigencia
     */
    public Integer getCodVigencia() {
        return codVigencia;
    }

    /**
     * @param codVigencia
     *            the codVigencia to set
     */
    public void setCodVigencia(Integer codVigencia) {
        this.codVigencia = codVigencia;
    }

    /**
     * @return the fecVigencia
     */
    public Date getFecVigencia() {
        return fecVigencia;
    }

    /**
     * @param fecVigencia
     *            the fecVigencia to set
     */
    public void setFecVigencia(Date fecVigencia) {
        this.fecVigencia = fecVigencia;
    }

}