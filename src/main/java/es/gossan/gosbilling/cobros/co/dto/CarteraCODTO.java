package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnore;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;

/**
 * Guarda las factutas que estan en deuda, deuda viva
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CarteraCODTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 259138294458931599L;

    /**
     * id --> private Long codIntroCartera;
     */

    private Date fecEfectividad;
    private Date fecAntiguedad;
    private Date fecVencimiento;
    private Date fecPago;
    private Date fecGeneracion;
    private Date fecRequerido;
    private Integer indRemesaExpres;
    private Long codConcepto;
    private Long codCentremi;
    private FacturaBIDTO factura; /* -->numFactura + numinterno(id) * */
    private Long codAbonado; // BI_ABONADO or CC_ABONADO ?? --> BI
    private Long codCliente;// BI_CLIENTE or CC_CLIENTE ?? --> BI
    private ClientesBIDTO cliente;
    private Long codIncidencia;
    private Double impSaldo;
    private Double impHaber;
    private Double impDebe;
    private Long tipDocum;
    private Long indFormapago;
    private String txtTitular;
    private String txtTitularAlt;
    private String txtNumformatopago;
    private transient Date fecRemesa;
    private Long indRefinanciacion;

    public CarteraCODTO() {
        fecRemesa = null;
    }

    public CarteraCODTO(Long idFactura) {
        this();
        this.setFactura(new FacturaBIDTO(idFactura));
    }

    public CarteraCODTO(FacturaBIDTO factura) {
        this();
        this.factura = factura;
    }

    @JsonIgnore
    public CarteraCODTO setCodIntroCartera(Long id) {
        super.setId(id);
        return this;
    }

    @JsonIgnore
    public CarteraCODTO setCodClienteObject(Long codCliente) {
        this.codCliente = codCliente;
        return this;
    }

    @JsonIgnore
    public CarteraCODTO setNumFactura(String numFactura) {
        if (factura == null) {
            factura = new FacturaBIDTO();
        }

        factura.setNumFactura(numFactura);
        return this;
    }

    @JsonIgnore
    public CarteraCODTO setTxtTitularObject(String titular) {
        this.txtTitular = titular;
        return this;
    }

    @JsonIgnore
    public CarteraCODTO setIdObject(Long id) {
        super.setId(id);
        return this;
    }

    /**
     * @return the sTipoDocumento
     */
    @JsonIgnore
    public String getsTipoDocumento() {
        TipoDocumentoEnum tdoc = TipoDocumentoEnum.inverse(tipDocum);
        if (tdoc != null) {
            return tdoc.getName();
        }
        return "";
    }

    @JsonIgnore
    public CarteraCODTO setIndFormapagoObject(Long idFormaPago) {
        this.setIndFormapago(idFormaPago);
        return this;
    }

    @JsonIgnore
    public CarteraCODTO setIndRemesaExtraObject(Integer indRemesaEx) {
        this.indRemesaExpres = indRemesaEx;
        return this;
    }

    @JsonIgnore
    public CarteraCODTO setTipDocumObject(Long tdoc) {
        this.tipDocum = tdoc;
        return this;
    }

    /**
     * @return the fecEfectividad
     */
    public Date getFecEfectividad() {
        return fecEfectividad;
    }

    /**
     * @param fecEfectividad
     *            the fecEfectividad to set
     */
    public void setFecEfectividad(Date fecEfectividad) {
        this.fecEfectividad = fecEfectividad;
    }

    /**
     * @return the fecAntiguedad
     */
    public Date getFecAntiguedad() {
        return fecAntiguedad;
    }

    /**
     * @param fecAntiguedad
     *            the fecAntiguedad to set
     */
    public void setFecAntiguedad(Date fecAntiguedad) {
        this.fecAntiguedad = fecAntiguedad;
    }

    /**
     * @return the fecVencimiento
     */
    public Date getFecVencimiento() {
        return fecVencimiento;
    }

    /**
     * @param fecVencimiento
     *            the fecVencimiento to set
     */
    public void setFecVencimiento(Date fecVencimiento) {
        this.fecVencimiento = fecVencimiento;
    }

    /**
     * @return the fecPago
     */
    public Date getFecPago() {
        return fecPago;
    }

    /**
     * @param fecPago
     *            the fecPago to set
     */
    public void setFecPago(Date fecPago) {
        this.fecPago = fecPago;
    }

    /**
     * @return the fecGeneracion
     */
    public Date getFecGeneracion() {
        return fecGeneracion;
    }

    /**
     * @param fecGeneracion
     *            the fecGeneracion to set
     */
    public void setFecGeneracion(Date fecGeneracion) {
        this.fecGeneracion = fecGeneracion;
    }

    /**
     * @return the fecRequerido
     */
    public Date getFecRequerido() {
        return fecRequerido;
    }

    /**
     * @param fecRequerido
     *            the fecRequerido to set
     */
    public void setFecRequerido(Date fecRequerido) {
        this.fecRequerido = fecRequerido;
    }

    /**
     * @return the indRemesaExpres
     */
    public Integer getIndRemesaExpres() {
        return indRemesaExpres;
    }

    /**
     * @param indRemesaExpres
     *            the indRemesaExpres to set
     */
    public void setIndRemesaExpres(Integer indRemesaExpres) {
        this.indRemesaExpres = indRemesaExpres;
    }

    /**
     * @return the codConcepto
     */
    public Long getCodConcepto() {
        return codConcepto;
    }

    /**
     * @param codConcepto
     *            the codConcepto to set
     */
    public void setCodConcepto(Long codConcepto) {
        this.codConcepto = codConcepto;
    }

    /**
     * @return the codCentremi
     */
    public Long getCodCentremi() {
        return codCentremi;
    }

    /**
     * @param codCentremi
     *            the codCentremi to set
     */
    public void setCodCentremi(Long codCentremi) {
        this.codCentremi = codCentremi;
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

    @JsonIgnore
    public ClientesBIDTO getCliente() {
        return cliente;
    }

    @JsonIgnore
    public void setCliente(ClientesBIDTO cliente) {
        this.cliente = cliente;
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
     * @return the impSaldo
     */
    public Double getImpSaldo() {
        return impSaldo;
    }

    /**
     * @param impSaldo
     *            the impSaldo to set
     */
    public void setImpSaldo(Double impSaldo) {
        this.impSaldo = impSaldo;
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
     * @return the txtTitular
     */
    public String getTxtTitular() {
        return txtTitular;
    }

    /**
     * @param txtTitular
     *            the txtTitular to set
     */
    public void setTxtTitular(String txtTitular) {
        this.txtTitular = txtTitular;
    }

    /**
     * @return the txtTitularAlt
     */
    public String getTxtTitularAlt() {
        return txtTitularAlt;
    }

    /**
     * @param txtTitularAlt
     *            the txtTitularAlt to set
     */
    public void setTxtTitularAlt(String txtTitularAlt) {
        this.txtTitularAlt = txtTitularAlt;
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
     * @return the fecRemesa
     */
    public Date getFecRemesa() {
        return fecRemesa;
    }

    /**
     * @param fecRemesa
     *            the fecRemesa to set
     */
    public void setFecRemesa(Date fecRemesa) {
        this.fecRemesa = fecRemesa;
    }

    /**
     * @return the indRefinanciacion
     */
    public final Long getIndRefinanciacion() {
        return indRefinanciacion;
    }

    /**
     * @param indRefinanciacion
     *            the indRefinanciacion to set
     */
    public final void setIndRefinanciacion(Long indRefinanciacion) {
        this.indRefinanciacion = indRefinanciacion;
    }

}