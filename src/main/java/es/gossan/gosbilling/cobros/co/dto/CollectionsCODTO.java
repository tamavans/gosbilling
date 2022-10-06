package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class CollectionsCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6125116155530396215L;

    private Long codIntroCartera; // bfnDesAplicarPagoDevolucion - bfnDesAplicarPago
    private Integer codCausa; // bfnDesAplicarPagoDevolucion -
    private String nomFichero; // bfnDesAplicarPagoDevolucion -

    private Date fecIni; // refinanciarDeuda -
    private Integer numMeses; // refinanciarDeuda -
    private Long codCliente; // refinanciarDeuda - vfnPagos
    private String titular; // refinanciarDeuda - vfnPagos
    private Long codFormaPago; // refinanciarDeuda - vfnPagos
    private String txtFormaPago; // refinanciarDeuda - vfnPagos
    private List<CarteraCODTO> deuda; // refinanciarDeuda -
    private Double impSegur;
    private Long codRemesa;

    private Long numfactinterno; // vfnPagos - bfnPasoACobros
    private String numFact; // vfnPagos
    private Integer codtipdocum; // vfnPagos
    private Date fecCargo; // vfnPagos
    private Integer codProceso; // vfnPagos
    private Integer codProcesoSubtipo; // PAGO_EFECTIVO(1), PAGO_TARJETA(2), PAGO_TRANSFERENCIA(3), PAGO_CHEQUE(4), STRIPE(5), PAYPAL(6), PAYME(7),
                                       // NO_ESPECIFICADO(0)
    private Double importe; // vfnPagos
    private Integer realizaPago; // vfnPagos
    private Integer codCentroEmisor; // vfnPagos
    private Long codCtaPago; // vfnPagos - campo opcional que selecciona la cuenta de destino.

    private String txtObservaciones;// vfnPagos

    private Long codPeriodo; // bfnPasoACobros
    private Long codClienteIni; // bfnPasoACobros
    private Long codClienteFin; // bfnPasoACobros

    private Date fecIntro;

    private Long codCabeceraCaja;

    private Date fecDesaplicacion;
    private Long indDesaplicacion;

    private Boolean checkCargoDevolucion;
    private Double importeDevolucion;
    private Long tipDocum;

    private Boolean soloAbonoFactura = null;

    private String user;

    // Es posible establecer un cobro por importe adicional, por ejemplo comisión bancaria
    private Double importeAdicional;
    private String txtObservacionesImporteAdicional;

    /*
     * codproceso 1- PAso Cobros 2 - Ajustes Interno 3 - Pagos manuales 4 - pago bancario 5 - pago por tarjeta 6 - refinanciaciones 8 - Prepagos
     * Telefonicos
     */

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
     * @return the fecIni
     */
    public Date getFecIni() {
        return fecIni;
    }

    /**
     * @param fecIni
     *            the fecIni to set
     */
    public void setFecIni(Date fecIni) {
        this.fecIni = fecIni;
    }

    /**
     * @return the numMeses
     */
    public Integer getNumMeses() {
        return numMeses;
    }

    /**
     * @param numMeses
     *            the numMeses to set
     */
    public void setNumMeses(Integer numMeses) {
        this.numMeses = numMeses;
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
     * @return the codFormaPago
     */
    public Long getCodFormaPago() {
        return codFormaPago;
    }

    /**
     * @param codFormaPago
     *            the codFormaPago to set
     */
    public void setCodFormaPago(Long codFormaPago) {
        this.codFormaPago = codFormaPago;
    }

    /**
     * @return the txtFormaPago
     */
    public String getTxtFormaPago() {
        return txtFormaPago;
    }

    /**
     * @param txtFormaPago
     *            the txtFormaPago to set
     */
    public void setTxtFormaPago(String txtFormaPago) {
        this.txtFormaPago = txtFormaPago;
    }

    /**
     * @return the codCausa
     */
    public Integer getCodCausa() {
        return codCausa;
    }

    /**
     * @param codCausa
     *            the codCausa to set
     */
    public void setCodCausa(Integer codCausa) {
        this.codCausa = codCausa;
    }

    /**
     * @return the nomFichero
     */
    public String getNomFichero() {
        return nomFichero;
    }

    /**
     * @param nomFichero
     *            the nomFichero to set
     */
    public void setNomFichero(String nomFichero) {
        this.nomFichero = nomFichero;
    }

    /**
     * @return the numfactinterno
     */
    public Long getNumfactinterno() {
        return numfactinterno;
    }

    /**
     * @param numfactinterno
     *            the numfactinterno to set
     */
    public void setNumfactinterno(Long numfactinterno) {
        this.numfactinterno = numfactinterno;
    }

    /**
     * @return the numFact
     */
    public String getNumFact() {
        return numFact;
    }

    /**
     * @param numFact
     *            the numFact to set
     */
    public void setNumFact(String numFact) {
        this.numFact = numFact;
    }

    /**
     * @return the codtipdocum
     */
    public Integer getCodtipdocum() {
        return codtipdocum;
    }

    /**
     * @param codtipdocum
     *            the codtipdocum to set
     */
    public void setCodtipdocum(Integer codtipdocum) {
        this.codtipdocum = codtipdocum;
    }

    /**
     * @return the fecCargo
     */
    public Date getFecCargo() {
        return fecCargo;
    }

    /**
     * @param fecCargo
     *            the fecCargo to set
     */
    public void setFecCargo(Date fecCargo) {
        this.fecCargo = fecCargo;
    }

    /**
     * @return the codProceso
     */
    public Integer getCodProceso() {
        return codProceso;
    }

    /**
     * @param codProceso
     *            the codProceso to set
     */
    public void setCodProceso(Integer codProceso) {
        this.codProceso = codProceso;
    }

    /**
     * @return the importe
     */
    public Double getImporte() {
        return importe;
    }

    /**
     * @param importe
     *            the importe to set
     */
    public void setImporte(Double importe) {
        this.importe = importe;
    }

    /**
     * @return the realizaPago
     */
    public Integer getRealizaPago() {
        return realizaPago;
    }

    /**
     * @param realizaPago
     *            the realizaPago to set
     */
    public void setRealizaPago(Integer realizaPago) {
        this.realizaPago = realizaPago;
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
     * @return the codCentroEmisor
     */
    public Integer getCodCentroEmisor() {
        return codCentroEmisor;
    }

    /**
     * @param codCentroEmisor
     *            the codCentroEmisor to set
     */
    public void setCodCentroEmisor(Integer codCentroEmisor) {
        this.codCentroEmisor = codCentroEmisor;
    }

    /**
     * @return the codPeriodo
     */
    public Long getCodPeriodo() {
        return codPeriodo;
    }

    /**
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    /**
     * @return the codClienteIni
     */
    public Long getCodClienteIni() {
        return codClienteIni;
    }

    /**
     * @param codClienteIni
     *            the codClienteIni to set
     */
    public void setCodClienteIni(Long codClienteIni) {
        this.codClienteIni = codClienteIni;
    }

    /**
     * @return the codClienteFin
     */
    public Long getCodClienteFin() {
        return codClienteFin;
    }

    /**
     * @param codClienteFin
     *            the codClienteFin to set
     */
    public void setCodClienteFin(Long codClienteFin) {
        this.codClienteFin = codClienteFin;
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
     * @return the codCtaPago
     */
    public final Long getCodCtaPago() {
        return codCtaPago;
    }

    /**
     * @param codCtaPago
     *            the codCtaPago to set
     */
    public final void setCodCtaPago(Long codCtaPago) {
        this.codCtaPago = codCtaPago;
    }

    /**
     * @return the deuda
     */
    public final List<CarteraCODTO> getDeuda() {
        return deuda;
    }

    /**
     * @param deuda
     *            the deuda to set
     */
    public final void setDeuda(List<CarteraCODTO> deuda) {
        this.deuda = deuda;
    }

    /**
     * @return the titular
     */
    public final String getTitular() {
        return titular;
    }

    /**
     * @param titular
     *            the titular to set
     */
    public final void setTitular(String titular) {
        this.titular = titular;
    }

    /**
     * @return the impSegur
     */
    public final Double getImpSegur() {
        return impSegur;
    }

    /**
     * @param impSegur
     *            the impSegur to set
     */
    public final void setImpSegur(Double impSegur) {
        this.impSegur = impSegur;
    }

    public Long getCodRemesa() {
        return codRemesa;
    }

    public void setCodRemesa(Long codRemesa) {
        this.codRemesa = codRemesa;
    }

    public Date getFecDesaplicacion() {
        return fecDesaplicacion;
    }

    public void setFecDesaplicacion(Date fecDesaplicacion) {
        this.fecDesaplicacion = fecDesaplicacion;
    }

    public Long getIndDesaplicacion() {
        return indDesaplicacion;
    }

    public void setIndDesaplicacion(Long indDesaplicacion) {
        this.indDesaplicacion = indDesaplicacion;
    }

    public Boolean getCheckCargoDevolucion() {
        return checkCargoDevolucion;
    }

    public void setCheckCargoDevolucion(Boolean checkCargoDevolucion) {
        this.checkCargoDevolucion = checkCargoDevolucion;
    }

    public Double getImporteDevolucion() {
        return importeDevolucion;
    }

    public void setImporteDevolucion(Double importeDevolucion) {
        this.importeDevolucion = importeDevolucion;
    }

    public Long getTipDocum() {
        return tipDocum;
    }

    public void setTipDocum(Long tipDocum) {
        this.tipDocum = tipDocum;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Boolean getSoloAbonoFactura() {
        return soloAbonoFactura;
    }

    public void setSoloAbonoFactura(Boolean soloAbonoFactura) {
        this.soloAbonoFactura = soloAbonoFactura;
    }

    public Integer getCodProcesoSubtipo() {
        return codProcesoSubtipo;
    }

    public void setCodProcesoSubtipo(Integer codProcesoSubtipo) {
        this.codProcesoSubtipo = codProcesoSubtipo;
    }

    public Double getImporteAdicional() {
        return importeAdicional;
    }

    public void setImporteAdicional(Double importeAdicional) {
        this.importeAdicional = importeAdicional;
    }

    public String getTxtObservacionesImporteAdicional() {
        return txtObservacionesImporteAdicional;
    }

    public void setTxtObservacionesImporteAdicional(String txtObservacionesImporteAdicional) {
        this.txtObservacionesImporteAdicional = txtObservacionesImporteAdicional;
    }

}
