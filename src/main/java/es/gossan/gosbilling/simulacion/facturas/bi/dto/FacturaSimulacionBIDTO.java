package es.gossan.gosbilling.simulacion.facturas.bi.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;

public class FacturaSimulacionBIDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -5896962350987195535L;

    /**
     * id --> private Long numFactinterno;
     **/
    private String numFactura;
    private String txtObsFactura;

    private Date fecHastaf;
    private Date fecInidatcobros;
    private Date fecDesdef;
    private Date fecVencimiento;
    private Date fecEmision;
    private Integer indPacobros;
    private Integer tipProceso;
    private Integer indPacontable;
    private Integer indImpresion;
    private Long codCdescuento;
    private Long codGrpimpresion;
    /* codProvincia, codPais, codLocalidad */
    private LocalidadGEDTO localidad;
    private Long numFactref;
    private CatImpositivaBIDTO catImpositiva;
    private Long codPeriodo; // BIPERIODOS
    private Long codCliente; // CLIENTES
    private Long codCentroEmisor;
    private Double totNeto;
    private Double acumDescuento;
    private Double acumIva;
    private Double totPagar;
    private Double totFactura;
    private Long tipDocum;
    private Long indFormapago;
    private Long indTitularPago;
    private String codPostal;
    private String txtPais;
    private String txtProvincia;
    private String txtLocalidad;
    private String txtLastApellido;
    private String txtNombre;
    private String txtApellido;
    private String txtIndfiscal;
    private String txtCalle;
    private String nomUsuarora;
    private String txtFicheroConta;
    private String txtNumformatopago;

    private Long codClienteDesde;
    private Long codClienteHasta;

    private Long indDeuda;
    private Long indCancelada;

    private Integer estado;
    private Double importeMin;
    private Double importeMax;
    private Date fecEmisionDesde;
    private Date fecEmisionHasta;
    private Date fecVencimientoDesde;
    private Date fecVencimientoHasta;

    private NumSerieBIDTO numSerieBIDTO;

    public FacturaSimulacionBIDTO() {
    }

    public FacturaSimulacionBIDTO(Long id) {
        this();
        this.setId(id);
    }

    /**
     * @return the numFactura
     */
    public String getNumFactura() {
        return numFactura;
    }

    /**
     * @param numFactura
     *            the numFactura to set
     */
    public void setNumFactura(String numFactura) {
        this.numFactura = numFactura;
    }

    /**
     * @return the txtObsFactura
     */
    public String getTxtObsFactura() {
        return txtObsFactura;
    }

    /**
     * @param txtObsFactura
     *            the txtObsFactura to set
     */
    public void setTxtObsFactura(String txtObsFactura) {
        this.txtObsFactura = txtObsFactura;
    }

    /**
     * @return the fecHastaf
     */
    public Date getFecHastaf() {
        return fecHastaf;
    }

    /**
     * @param fecHastaf
     *            the fecHastaf to set
     */
    public void setFecHastaf(Date fecHastaf) {
        this.fecHastaf = fecHastaf;
    }

    /**
     * @return the fecInidatcobros
     */
    public Date getFecInidatcobros() {
        return fecInidatcobros;
    }

    /**
     * @param fecInidatcobros
     *            the fecInidatcobros to set
     */
    public void setFecInidatcobros(Date fecInidatcobros) {
        this.fecInidatcobros = fecInidatcobros;
    }

    /**
     * @return the fecDesdef
     */
    public Date getFecDesdef() {
        return fecDesdef;
    }

    /**
     * @param fecDesdef
     *            the fecDesdef to set
     */
    public void setFecDesdef(Date fecDesdef) {
        this.fecDesdef = fecDesdef;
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
     * @return the fecEmision
     */
    public Date getFecEmision() {
        return fecEmision;
    }

    /**
     * @param fecEmision
     *            the fecEmision to set
     */
    public void setFecEmision(Date fecEmision) {
        this.fecEmision = fecEmision;
    }

    /**
     * @return the indPacobros
     */
    public Integer getIndPacobros() {
        return indPacobros;
    }

    /**
     * @param indPacobros
     *            the indPacobros to set
     */
    public void setIndPacobros(Integer indPacobros) {
        this.indPacobros = indPacobros;
    }

    /**
     * @return the tipProceso
     */
    public Integer getTipProceso() {
        return tipProceso;
    }

    /**
     * @param tipProceso
     *            the tipProceso to set
     */
    public void setTipProceso(Integer tipProceso) {
        this.tipProceso = tipProceso;
    }

    /**
     * @return the indPacontable
     */
    public Integer getIndPacontable() {
        return indPacontable;
    }

    /**
     * @param indPacontable
     *            the indPacontable to set
     */
    public void setIndPacontable(Integer indPacontable) {
        this.indPacontable = indPacontable;
    }

    /**
     * @return the indImpresion
     */
    public Integer getIndImpresion() {
        return indImpresion;
    }

    /**
     * @param indImpresion
     *            the indImpresion to set
     */
    public void setIndImpresion(Integer indImpresion) {
        this.indImpresion = indImpresion;
    }

    /**
     * @return the codCdescuento
     */
    public Long getCodCdescuento() {
        return codCdescuento;
    }

    /**
     * @param codCdescuento
     *            the codCdescuento to set
     */
    public void setCodCdescuento(Long codCdescuento) {
        this.codCdescuento = codCdescuento;
    }

    /**
     * @return the codGrpimpresion
     */
    public Long getCodGrpimpresion() {
        return codGrpimpresion;
    }

    /**
     * @param codGrpimpresion
     *            the codGrpimpresion to set
     */
    public void setCodGrpimpresion(Long codGrpimpresion) {
        this.codGrpimpresion = codGrpimpresion;
    }

    /**
     * @return the localidad
     */
    public LocalidadGEDTO getLocalidad() {
        return localidad;
    }

    /**
     * @param localidad
     *            the localidad to set
     */
    public void setLocalidad(LocalidadGEDTO localidad) {
        this.localidad = localidad;
    }

    /**
     * @return the numFactref
     */
    public Long getNumFactref() {
        return numFactref;
    }

    /**
     * @param numFactref
     *            the numFactref to set
     */
    public void setNumFactref(Long numFactref) {
        this.numFactref = numFactref;
    }

    /**
     * @return the catImpositiva
     */
    public CatImpositivaBIDTO getCatImpositiva() {
        return catImpositiva;
    }

    /**
     * @param catImpositiva
     *            the catImpositiva to set
     */
    public void setCatImpositiva(CatImpositivaBIDTO catImpositiva) {
        this.catImpositiva = catImpositiva;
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
     * @return the codCentroEmisor
     */
    public Long getCodCentroEmisor() {
        return codCentroEmisor;
    }

    /**
     * @param codCentroEmisor
     *            the codCentroEmisor to set
     */
    public void setCodCentroEmisor(Long codCentroEmisor) {
        this.codCentroEmisor = codCentroEmisor;
    }

    /**
     * @return the totNeto
     */
    public Double getTotNeto() {
        return totNeto;
    }

    /**
     * @param totNeto
     *            the totNeto to set
     */
    public void setTotNeto(Double totNeto) {
        this.totNeto = totNeto;
    }

    /**
     * @return the acumDescuento
     */
    public Double getAcumDescuento() {
        return acumDescuento;
    }

    /**
     * @param acumDescuento
     *            the acumDescuento to set
     */
    public void setAcumDescuento(Double acumDescuento) {
        this.acumDescuento = acumDescuento;
    }

    /**
     * @return the acumIva
     */
    public Double getAcumIva() {
        return acumIva;
    }

    /**
     * @param acumIva
     *            the acumIva to set
     */
    public void setAcumIva(Double acumIva) {
        this.acumIva = acumIva;
    }

    /**
     * @return the totPagar
     */
    public Double getTotPagar() {
        return totPagar;
    }

    /**
     * @param totPagar
     *            the totPagar to set
     */
    public void setTotPagar(Double totPagar) {
        this.totPagar = totPagar;
    }

    /**
     * @return the totFactura
     */
    public Double getTotFactura() {
        return totFactura;
    }

    /**
     * @param totFactura
     *            the totFactura to set
     */
    public void setTotFactura(Double totFactura) {
        this.totFactura = totFactura;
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
     * @return the indTitularPago
     */
    public Long getIndTitularPago() {
        return indTitularPago;
    }

    /**
     * @param indTitularPago
     *            the indTitularPago to set
     */
    public void setIndTitularPago(Long indTitularPago) {
        this.indTitularPago = indTitularPago;
    }

    /**
     * @return the codPostal
     */
    public String getCodPostal() {
        return codPostal;
    }

    /**
     * @param codPostal
     *            the codPostal to set
     */
    public void setCodPostal(String codPostal) {
        this.codPostal = codPostal;
    }

    /**
     * @return the txtPais
     */
    public String getTxtPais() {
        return txtPais;
    }

    /**
     * @param txtPais
     *            the txtPais to set
     */
    public void setTxtPais(String txtPais) {
        this.txtPais = txtPais;
    }

    /**
     * @return the txtProvincia
     */
    public String getTxtProvincia() {
        return txtProvincia;
    }

    /**
     * @param txtProvincia
     *            the txtProvincia to set
     */
    public void setTxtProvincia(String txtProvincia) {
        this.txtProvincia = txtProvincia;
    }

    /**
     * @return the txtLocalidad
     */
    public String getTxtLocalidad() {
        return txtLocalidad;
    }

    /**
     * @param txtLocalidad
     *            the txtLocalidad to set
     */
    public void setTxtLocalidad(String txtLocalidad) {
        this.txtLocalidad = txtLocalidad;
    }

    /**
     * @return the txtLastApellido
     */
    public String getTxtLastApellido() {
        return txtLastApellido;
    }

    /**
     * @param txtLastApellido
     *            the txtLastApellido to set
     */
    public void setTxtLastApellido(String txtLastApellido) {
        this.txtLastApellido = txtLastApellido;
    }

    /**
     * @return the txtNombre
     */
    public String getTxtNombre() {
        return txtNombre;
    }

    /**
     * @param txtNombre
     *            the txtNombre to set
     */
    public void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    /**
     * @return the txtApellido
     */
    public String getTxtApellido() {
        return txtApellido;
    }

    /**
     * @param txtApellido
     *            the txtApellido to set
     */
    public void setTxtApellido(String txtApellido) {
        this.txtApellido = txtApellido;
    }

    /**
     * @return the txtIndfiscal
     */
    public String getTxtIndfiscal() {
        return txtIndfiscal;
    }

    /**
     * @param txtIndfiscal
     *            the txtIndfiscal to set
     */
    public void setTxtIndfiscal(String txtIndfiscal) {
        this.txtIndfiscal = txtIndfiscal;
    }

    /**
     * @return the txtCalle
     */
    public String getTxtCalle() {
        return txtCalle;
    }

    /**
     * @param txtCalle
     *            the txtCalle to set
     */
    public void setTxtCalle(String txtCalle) {
        this.txtCalle = txtCalle;
    }

    /**
     * @return the nomUsuarora
     */
    public String getNomUsuarora() {
        return nomUsuarora;
    }

    /**
     * @param nomUsuarora
     *            the nomUsuarora to set
     */
    public void setNomUsuarora(String nomUsuarora) {
        this.nomUsuarora = nomUsuarora;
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
     * @return the codClienteDesde
     */
    public Long getCodClienteDesde() {
        return codClienteDesde;
    }

    /**
     * @param codClienteDesde
     *            the codClienteDesde to set
     */
    public void setCodClienteDesde(Long codClienteDesde) {
        this.codClienteDesde = codClienteDesde;
    }

    /**
     * @return the codClienteHasta
     */
    public Long getCodClienteHasta() {
        return codClienteHasta;
    }

    /**
     * @param codClienteHasta
     *            the codClienteHasta to set
     */
    public void setCodClienteHasta(Long codClienteHasta) {
        this.codClienteHasta = codClienteHasta;
    }

    /**
     * @return the estado
     */
    public Integer getEstado() {
        return estado;
    }

    /**
     * @param estado
     *            the estado to set
     */
    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    /**
     * @return the importeMin
     */
    public Double getImporteMin() {
        return importeMin;
    }

    /**
     * @param importeMin
     *            the importeMin to set
     */
    public void setImporteMin(Double importeMin) {
        this.importeMin = importeMin;
    }

    /**
     * @return the importeMax
     */
    public Double getImporteMax() {
        return importeMax;
    }

    /**
     * @param importeMax
     *            the importeMax to set
     */
    public void setImporteMax(Double importeMax) {
        this.importeMax = importeMax;
    }

    /**
     * @return the fecEmisionDesde
     */
    public Date getFecEmisionDesde() {
        return fecEmisionDesde;
    }

    /**
     * @param fecEmisionDesde
     *            the fecEmisionDesde to set
     */
    public void setFecEmisionDesde(Date fecEmisionDesde) {
        this.fecEmisionDesde = fecEmisionDesde;
    }

    /**
     * @return the fecEmisionHasta
     */
    public Date getFecEmisionHasta() {
        return fecEmisionHasta;
    }

    /**
     * @param fecEmisionHasta
     *            the fecEmisionHasta to set
     */
    public void setFecEmisionHasta(Date fecEmisionHasta) {
        this.fecEmisionHasta = fecEmisionHasta;
    }

    /**
     * @return the fecVencimientoDesde
     */
    public Date getFecVencimientoDesde() {
        return fecVencimientoDesde;
    }

    /**
     * @param fecVencimientoDesde
     *            the fecVencimientoDesde to set
     */
    public void setFecVencimientoDesde(Date fecVencimientoDesde) {
        this.fecVencimientoDesde = fecVencimientoDesde;
    }

    /**
     * @return the fecVencimientoHasta
     */
    public Date getFecVencimientoHasta() {
        return fecVencimientoHasta;
    }

    /**
     * @param fecVencimientoHasta
     *            the fecVencimientoHasta to set
     */
    public void setFecVencimientoHasta(Date fecVencimientoHasta) {
        this.fecVencimientoHasta = fecVencimientoHasta;
    }

    /**
     * @return the indDeuda
     */
    public Long getIndDeuda() {
        return indDeuda;
    }

    /**
     * @param indDeuda
     *            the indDeuda to set
     */
    public void setIndDeuda(Long indDeuda) {
        this.indDeuda = indDeuda;
    }

    /**
     * @return the indCancelada
     */
    public Long getIndCancelada() {
        return indCancelada;
    }

    /**
     * @param indCancelada
     *            the indCancelada to set
     */
    public void setIndCancelada(Long indCancelada) {
        this.indCancelada = indCancelada;
    }

    public NumSerieBIDTO getNumSerieBIDTO() {
        return numSerieBIDTO;
    }

    public void setNumSerieBIDTO(NumSerieBIDTO numSerieBIDTO) {
        this.numSerieBIDTO = numSerieBIDTO;
    }

}