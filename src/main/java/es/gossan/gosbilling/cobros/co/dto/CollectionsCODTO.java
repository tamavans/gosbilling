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
    private Boolean checkBloqueaoCliente;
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
    /**
     * <p>
     * 2023-11-07 MGP
     * </p>
     * <p>
     * Tras revisar el código realizarPago se debería eliminar o transformar a un booleano. Por lo que he podido ver se utilizar para verificar si el
     * importe del pago es válido.
     * </p>
     * <p>
     * He establecido que si no se indica nada por defecto se revise el importe.
     * </p>
     */
    private Integer realizaPago;
    private Integer codCentroEmisor; // vfnPagos
    private Long codCtaPago; // Código de cuenta contable asociado al pago de una deuda.
    private Long codCtaDesaplicado; // Código de cuenta contable asociado a la devolución de una deuda.

    private String txtObservaciones;// vfnPagos

    private Long codPeriodo; // bfnPasoACobros
    private Long codClienteIni; // bfnPasoACobros
    private Long codClienteFin; // bfnPasoACobros

    private Date fecIntro;

    private Date fecDesaplicacion;
    private Long indDesaplicacion;

    private Boolean checkCargoDevolucion;
    private Double importeDevolucion;
    private Long tipDocum;

    private Boolean soloAbonoFactura = null;

    // Es posible establecer un cobro por importe adicional, por ejemplo comisión bancaria
    private Double importeAdicional;
    private String txtObservacionesImporteAdicional;

    public Long getCodIntroCartera() {
        return codIntroCartera;
    }

    public void setCodIntroCartera(Long codIntroCartera) {
        this.codIntroCartera = codIntroCartera;
    }

    public Date getFecIni() {
        return fecIni;
    }

    public void setFecIni(Date fecIni) {
        this.fecIni = fecIni;
    }

    public Integer getNumMeses() {
        return numMeses;
    }

    public void setNumMeses(Integer numMeses) {
        this.numMeses = numMeses;
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public Long getCodFormaPago() {
        return codFormaPago;
    }

    public void setCodFormaPago(Long codFormaPago) {
        this.codFormaPago = codFormaPago;
    }

    public String getTxtFormaPago() {
        return txtFormaPago;
    }

    public void setTxtFormaPago(String txtFormaPago) {
        this.txtFormaPago = txtFormaPago;
    }

    public Integer getCodCausa() {
        return codCausa;
    }

    public void setCodCausa(Integer codCausa) {
        this.codCausa = codCausa;
    }

    public String getNomFichero() {
        return nomFichero;
    }

    public void setNomFichero(String nomFichero) {
        this.nomFichero = nomFichero;
    }

    public Long getNumfactinterno() {
        return numfactinterno;
    }

    public void setNumfactinterno(Long numfactinterno) {
        this.numfactinterno = numfactinterno;
    }

    public String getNumFact() {
        return numFact;
    }

    public void setNumFact(String numFact) {
        this.numFact = numFact;
    }

    public Integer getCodtipdocum() {
        return codtipdocum;
    }

    public void setCodtipdocum(Integer codtipdocum) {
        this.codtipdocum = codtipdocum;
    }

    public Date getFecCargo() {
        return fecCargo;
    }

    public void setFecCargo(Date fecCargo) {
        this.fecCargo = fecCargo;
    }

    public Integer getCodProceso() {
        return codProceso;
    }

    public void setCodProceso(Integer codProceso) {
        this.codProceso = codProceso;
    }

    public Double getImporte() {
        return importe;
    }

    public void setImporte(Double importe) {
        this.importe = importe;
    }

    public Integer getRealizaPago() {
        return realizaPago;
    }

    public void setRealizaPago(Integer realizaPago) {
        this.realizaPago = realizaPago;
    }

    public String getTxtObservaciones() {
        return txtObservaciones;
    }

    public void setTxtObservaciones(String txtObservaciones) {
        this.txtObservaciones = txtObservaciones;
    }

    public Date getFecIntro() {
        return fecIntro;
    }

    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    public Integer getCodCentroEmisor() {
        return codCentroEmisor;
    }

    public void setCodCentroEmisor(Integer codCentroEmisor) {
        this.codCentroEmisor = codCentroEmisor;
    }

    public Long getCodPeriodo() {
        return codPeriodo;
    }

    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    public Long getCodClienteIni() {
        return codClienteIni;
    }

    public void setCodClienteIni(Long codClienteIni) {
        this.codClienteIni = codClienteIni;
    }

    public Long getCodClienteFin() {
        return codClienteFin;
    }

    public void setCodClienteFin(Long codClienteFin) {
        this.codClienteFin = codClienteFin;
    }

    public final Long getCodCtaPago() {
        return codCtaPago;
    }

    public final void setCodCtaPago(Long codCtaPago) {
        this.codCtaPago = codCtaPago;
    }

    public final List<CarteraCODTO> getDeuda() {
        return deuda;
    }

    public final void setDeuda(List<CarteraCODTO> deuda) {
        this.deuda = deuda;
    }

    public final String getTitular() {
        return titular;
    }

    public final void setTitular(String titular) {
        this.titular = titular;
    }

    public final Double getImpSegur() {
        return impSegur;
    }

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

    public Boolean getSoloAbonoFactura() {
        return soloAbonoFactura;
    }

    public void setSoloAbonoFactura(Boolean soloAbonoFactura) {
        this.soloAbonoFactura = soloAbonoFactura;
    }

    public Boolean getCheckBloqueaoCliente() {
        return checkBloqueaoCliente;
    }

    public void setCheckBloqueaoCliente(Boolean checkBloqueaoCliente) {
        this.checkBloqueaoCliente = checkBloqueaoCliente;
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

    public Long getCodCtaDesaplicado() {
        return codCtaDesaplicado;
    }

    public void setCodCtaDesaplicado(Long codCtaDesaplicado) {
        this.codCtaDesaplicado = codCtaDesaplicado;
    }

}
