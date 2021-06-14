package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class ReferenciasRemesaCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2974299332777755809L;

    private Long codCliente;
    private String refRemesa;
    private Long codRemesa;
    private Date fecMandato;
    private String txtCtaAct;
    private String txtCtaAnt;

    public ReferenciasRemesaCODTO() {
    }

    public ReferenciasRemesaCODTO(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the codCliente
     */
    public final Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public final void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the refRemesa
     */
    public final String getRefRemesa() {
        return refRemesa;
    }

    /**
     * @param refRemesa
     *            the refRemesa to set
     */
    public final void setRefRemesa(String refRemesa) {
        this.refRemesa = refRemesa;
    }

    /**
     * @return the codRemesa
     */
    public final Long getCodRemesa() {
        return codRemesa;
    }

    /**
     * @param codRemesa
     *            the codRemesa to set
     */
    public final void setCodRemesa(Long codRemesa) {
        this.codRemesa = codRemesa;
    }

    /**
     * @return the fecMandato
     */
    public final Date getFecMandato() {
        return fecMandato;
    }

    /**
     * @param fecMandato
     *            the fecMandato to set
     */
    public final void setFecMandato(Date fecMandato) {
        this.fecMandato = fecMandato;
    }

    /**
     * @return the txtCtaAct
     */
    public final String getTxtCtaAct() {
        return txtCtaAct;
    }

    /**
     * @param txtCtaAct
     *            the txtCtaAct to set
     */
    public final void setTxtCtaAct(String txtCtaAct) {
        this.txtCtaAct = txtCtaAct;
    }

    /**
     * @return the txtCtaAnt
     */
    public final String getTxtCtaAnt() {
        return txtCtaAnt;
    }

    /**
     * @param txtCtaAnt
     *            the txtCtaAnt to set
     */
    public final void setTxtCtaAnt(String txtCtaAnt) {
        this.txtCtaAnt = txtCtaAnt;
    }

}
