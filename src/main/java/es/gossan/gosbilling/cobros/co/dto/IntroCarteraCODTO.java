package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;

/**
 * son movimientos, todos los movimientos de pago y devolucoines sobre las facturas
 * 
 * @author jmsanchezmartagon
 * 
 */
public class IntroCarteraCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2072044931458201818L;

    private Date fecIntro;
    private Date fecDesaplicacion;
    private Date indContable;
    private FacturaBIDTO factura; // numFactinterno;
    private Long codAbonado;
    private Long codCliente;
    private Long codIncidencia;
    private Long codRemesa;
    private Long indRefinanciacion;
    private Double impDebe;
    private Double impHaber;
    private Double impImporte;
    private Long codIntroCartera;
    private Long indDesaplicado; // 0 no desaplicado, 1 desaplicado
    private Long tipDocum;
    private Long indFormapago;
    private Long codOrigenIntro;
    private String txtFicheroConta;
    private String txtObservaciones;
    private String txtNumformatopago;
    private String usuario;
    private Boolean maxFecIntro; // si no es null, el find busca por fec_intro por el max de esa factura.
    private Long codCabeceraCaja;
    private Long codCtaCaja; // En base de datos COD_CTA_PAGO. Código de cuenta contable asociado al pago de una deuda.
    private String numFacturaAbonada;
    private Long codRefCartera;
    private String txtTitular;
    private Long codOrigenIntroSubtipo;
    private String mandato;
    private String txtObsDesaplicado;
    private Long codCtaDesaplicado; // En base de datos COD_CTACONTABLE. Código de cuenta contable asociado a la devolución de una deuda.

    public IntroCarteraCODTO() {
        maxFecIntro = null;
        codOrigenIntroSubtipo = null;
    }

    public IntroCarteraCODTO(Long factura) {
        this();
        this.setFactura(new FacturaBIDTO(factura));
    }

    public final IntroCarteraCODTO setFactura(Long factura) {
        if (this.getFactura() == null) {
            this.setFactura(new FacturaBIDTO(factura));
        } else {
            this.getFactura().setId(factura);
        }
        return this;
    }

    public IntroCarteraCODTO setNumFactura(String numFactura) {
        if (factura == null) {
            factura = new FacturaBIDTO();
        }
        factura.setNumFactura(numFactura);
        return this;
    }

    public IntroCarteraCODTO setCodIntroCarteraObject(Long codIntroCartera) {
        this.codIntroCartera = codIntroCartera;
        return this;
    }

    public IntroCarteraCODTO setIndRefinanciacionObject(Long indRefinanciacion) {
        this.indRefinanciacion = indRefinanciacion;
        return this;
    }

    /**
     * @return the sTipoDocumento
     */
    public String getsTipoDocumento() {
        TipoDocumentoEnum tdoc = TipoDocumentoEnum.inverse(tipDocum);
        if (tdoc != null) {
            return tdoc.getName();
        }
        return "";
    }

    /**
     * @return the fecIntro
     */
    public Date getFecIntro() {
        return fecIntro;
    }

    /**
     * @param fecIntro
     *            the fecIntro to set
     */
    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    /**
     * @return the fecDesaplicacion
     */
    public Date getFecDesaplicacion() {
        return fecDesaplicacion;
    }

    /**
     * @param fecDesaplicacion
     *            the fecDesaplicacion to set
     */
    public void setFecDesaplicacion(Date fecDesaplicacion) {
        this.fecDesaplicacion = fecDesaplicacion;
    }

    /**
     * @return the indContable
     */
    public Date getIndContable() {
        return indContable;
    }

    /**
     * @param indContable
     *            the indContable to set
     */
    public void setIndContable(Date indContable) {
        this.indContable = indContable;
    }

    /**
     * @return the factura
     */
    public FacturaBIDTO getFactura() {
        return factura;
    }

    /**
     * @param factura
     *            the factura to set
     */
    public void setFactura(FacturaBIDTO factura) {
        this.factura = factura;
    }

    /**
     * @return the codAbonado
     */
    public Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the codIncidencia
     */
    public Long getCodIncidencia() {
        return codIncidencia;
    }

    /**
     * @param codIncidencia
     *            the codIncidencia to set
     */
    public void setCodIncidencia(Long codIncidencia) {
        this.codIncidencia = codIncidencia;
    }

    /**
     * @return the codRemesa
     */
    public Long getCodRemesa() {
        return codRemesa;
    }

    /**
     * @param codRemesa
     *            the codRemesa to set
     */
    public void setCodRemesa(Long codRemesa) {
        this.codRemesa = codRemesa;
    }

    /**
     * @return the indRefinanciacion
     */
    public Long getIndRefinanciacion() {
        return indRefinanciacion;
    }

    /**
     * @param indRefinanciacion
     *            the indRefinanciacion to set
     */
    public void setIndRefinanciacion(Long indRefinanciacion) {
        this.indRefinanciacion = indRefinanciacion;
    }

    /**
     * @return the impDebe
     */
    public Double getImpDebe() {
        return impDebe;
    }

    /**
     * @param impDebe
     *            the impDebe to set
     */
    public void setImpDebe(Double impDebe) {
        this.impDebe = impDebe;
    }

    /**
     * @return the impHaber
     */
    public Double getImpHaber() {
        return impHaber;
    }

    /**
     * @param impHaber
     *            the impHaber to set
     */
    public void setImpHaber(Double impHaber) {
        this.impHaber = impHaber;
    }

    /**
     * @return the codIntroCartera
     */
    public Long getCodIntroCartera() {
        return codIntroCartera;
    }

    /**
     * @param codIntroCartera
     *            the codIntroCartera to set
     */
    public void setCodIntroCartera(Long codIntroCartera) {
        this.codIntroCartera = codIntroCartera;
    }

    /**
     * @param codIntroCartera
     *            the codIntroCartera to set
     */
    public IntroCarteraCODTO setOBJCodIntroCartera(Long codIntroCartera) {
        this.codIntroCartera = codIntroCartera;
        return this;
    }

    /**
     * @return the indDesaplicado
     */
    public Long getIndDesaplicado() {
        return indDesaplicado;
    }

    /**
     * @param indDesaplicado
     *            the indDesaplicado to set
     */
    public void setIndDesaplicado(Long indDesaplicado) {
        this.indDesaplicado = indDesaplicado;
    }

    /**
     * @return the tipDocum
     */
    public Long getTipDocum() {
        return tipDocum;
    }

    /**
     * @param tipDocum
     *            the tipDocum to set
     */
    public void setTipDocum(Long tipDocum) {
        this.tipDocum = tipDocum;
    }

    /**
     * @return the indFormapago
     */
    public Long getIndFormapago() {
        return indFormapago;
    }

    /**
     * @param indFormapago
     *            the indFormapago to set
     */
    public void setIndFormapago(Long indFormapago) {
        this.indFormapago = indFormapago;
    }

    /**
     * @return the codOrigenIntro
     */
    public Long getCodOrigenIntro() {
        return codOrigenIntro;
    }

    /**
     * @param codOrigenIntro
     *            the codOrigenIntro to set
     */
    public IntroCarteraCODTO setCodOrigenIntro(Long codOrigenIntro) {
        this.codOrigenIntro = codOrigenIntro;
        return this;
    }

    /**
     * @return the txtFicheroConta
     */
    public String getTxtFicheroConta() {
        return txtFicheroConta;
    }

    /**
     * @param txtFicheroConta
     *            the txtFicheroConta to set
     */
    public void setTxtFicheroConta(String txtFicheroConta) {
        this.txtFicheroConta = txtFicheroConta;
    }

    /**
     * @return the txtObservaciones
     */
    public String getTxtObservaciones() {
        return txtObservaciones;
    }

    /**
     * @param txtObservaciones
     *            the txtObservaciones to set
     */
    public void setTxtObservaciones(String txtObservaciones) {
        this.txtObservaciones = txtObservaciones;
    }

    /**
     * @return the txtNumformatopago
     */
    public String getTxtNumformatopago() {
        return txtNumformatopago;
    }

    /**
     * @param txtNumformatopago
     *            the txtNumformatopago to set
     */
    public void setTxtNumformatopago(String txtNumformatopago) {
        this.txtNumformatopago = txtNumformatopago;
    }

    /**
     * @return the usuario
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * @param usuario
     *            the usuario to set
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /**
     * @return the impImporte
     */
    public Double getImpImporte() {
        return impImporte;
    }

    /**
     * @param impImporte
     *            the impImporte to set
     */
    public void setImpImporte(Double impImporte) {
        this.impImporte = impImporte;
    }

    /**
     * @return the maxFecIntro
     */
    public Boolean getMaxFecIntro() {
        return maxFecIntro;
    }

    /**
     * @param maxFecIntro
     *            the maxFecIntro to set
     */
    public void setMaxFecIntro(Boolean maxFecIntro) {
        this.maxFecIntro = maxFecIntro;
    }

    /**
     * @return the codCabeceraCaja
     */
    public Long getCodCabeceraCaja() {
        return codCabeceraCaja;
    }

    /**
     * @param codCabeceraCaja
     *            the codCabeceraCaja to set
     */
    public void setCodCabeceraCaja(Long codCabeceraCaja) {
        this.codCabeceraCaja = codCabeceraCaja;
    }

    /**
     * @return the codCtaCaja
     */
    public final Long getCodCtaCaja() {
        return codCtaCaja;
    }

    /**
     * @param codCtaCaja
     *            the codCtaCaja to set
     */
    public final void setCodCtaCaja(Long codCtaCaja) {
        this.codCtaCaja = codCtaCaja;
    }

    /**
     * @return the numFacturaAbonada
     */
    public final String getNumFacturaAbonada() {
        return numFacturaAbonada;
    }

    /**
     * @param numFacturaAbonada
     *            the numFacturaAbonada to set
     */
    public final void setNumFacturaAbonada(String numFacturaAbonada) {
        this.numFacturaAbonada = numFacturaAbonada;
    }

    /**
     * @return the codRefCartera
     */
    public final Long getCodRefCartera() {
        return codRefCartera;
    }

    /**
     * @param codRefCartera
     *            the codRefCartera to set
     */
    public final void setCodRefCartera(Long codRefCartera) {
        this.codRefCartera = codRefCartera;
    }

    public String getTxtTitular() {
        return txtTitular;
    }

    public void setTxtTitular(String txtTitular) {
        this.txtTitular = txtTitular;
    }

    public Long getCodOrigenIntroSubtipo() {
        return codOrigenIntroSubtipo;
    }

    public void setCodOrigenIntroSubtipo(Long codOrigenIntroSubtipo) {
        this.codOrigenIntroSubtipo = codOrigenIntroSubtipo;
    }

    public String getMandato() {
        return mandato;
    }

    public void setMandato(String mandato) {
        this.mandato = mandato;
    }

    public String getTxtObsDesaplicado() {
        return txtObsDesaplicado;
    }

    public void setTxtObsDesaplicado(String txtObsDesaplicado) {
        this.txtObsDesaplicado = txtObsDesaplicado;
    }

    public Long getCodCtaDesaplicado() {
        return codCtaDesaplicado;
    }

    public void setCodCtaDesaplicado(Long codCtaDesaplicado) {
        this.codCtaDesaplicado = codCtaDesaplicado;
    }

}