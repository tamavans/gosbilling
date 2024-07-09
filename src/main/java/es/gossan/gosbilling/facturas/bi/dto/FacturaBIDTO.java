package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;

public class FacturaBIDTO extends BasicDTO {

    /**
     * UID
     */
    private static final long serialVersionUID = -1047752160246628672L;

    /**
     * id --> private Long numFactinterno;
     **/
    private Long oldNumFactInterno;
    private String numFactura;
    private String txtObsFactura;

    private Date fecHastaf;
    private Date fecInidatcobros;
    private Date fecDesdef;
    private Date fecVencimiento;
    private Date fecEmision;
    // ind_pasocobros = 0 NO esta en cobros
    // ind_pasocobros = 1 esta en cobros
    // ind_pasocobros = 2 esta en cobros, es un abono que ha encontrado la factura y se pasa automáticamente

    private Integer indPacobros;
    private Integer tipProceso;
    private Integer indPacontable;
    private Integer indImpresion;
    private Integer indModificada; // indica si una factura ha sido modificada ( 1, en otro caso es la original.)
    private Long codCdescuento;
    private Long codGrpimpresion;
    /* codProvincia, codPais, codLocalidad */
    private LocalidadGEDTO localidad;
    private Long numFactref;
    private String numFacturaRetificada;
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
    private String txtFormapago;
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

    // filtros para le buscador de facturas
    private Boolean simulacion;
    private Integer estado;
    private Double importeMin;
    private Double importeMax;
    private Date fecEmisionDesde;
    private Date fecEmisionHasta;
    private Date fecVencimientoDesde;
    private Date fecVencimientoHasta;
    private Date fecEnvio;

    private List<FacturaConceptoBIDTO> conceptos;

    private String mail;

    private ClienteCCDTO clienteDTO = null;
    // este indicador tiene los siguientes valores 0= no Enviado ; 1= Enviado M340 2=Enviado SII 3=Modificado tras envio a SII
    private Integer indLibroIva;

    // indica el tipo de factura que se crea en la operación de alta factura.
    private Integer modoFactura;

    private NumSerieBIDTO numSerieBIDTO;

    private Long codClienteFacturaGsParam; // Especial para Avatel para facturar por las cuentas facturas de los cliente

    private Integer b2BrouterInvoiceId;
    private Integer codCtaFacturacion; // Indica el identificador de la factura de cliente para la multifactura.

    public FacturaBIDTO() {
    }

    public FacturaBIDTO(Long id) {
        this();
        this.setId(id);
    }

    @JsonIgnore
    public FacturaBIDTO setCodPeriodoObject(Long codPeriodo) {
        setCodPeriodo(codPeriodo);
        return this;
    }

    @JsonIgnore
    public FacturaBIDTO setNumFacturaObject(String numFactura) {
        setNumFactura(numFactura);
        return this;
    }

    @JsonIgnore
    public String getSinpleTag() {
        if (tipDocum != null) {
            TipoDocumentoEnum t = TipoDocumentoEnum.inverse(tipDocum);
            if (t != null) {
                return String.valueOf(t.getAcronimo());
            }
        }
        return "";
    }

    @JsonIgnore
    public String getTitular() {
        String titular = "";
        if (!StringUtils.isBlank(txtNombre)) {
            titular = StringUtils.trim(txtNombre);
        }
        if (!StringUtils.isBlank(txtApellido)) {

            titular += " " + StringUtils.trim(txtApellido);
        }
        if (!StringUtils.isBlank(txtLastApellido)) {
            titular += " " + StringUtils.trim(txtLastApellido);
        }
        return titular;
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
     * @param indPacobros
     *            the indPacobros to set
     */
    @JsonIgnore
    public FacturaBIDTO setOBJIndPacobros(Integer indPacobros) {
        this.indPacobros = indPacobros;
        return this;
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
    public FacturaBIDTO setNumFactref(Long numFactref) {
        this.numFactref = numFactref;
        return this;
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
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public FacturaBIDTO setOBJCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
        return this;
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
     * @return the bindImpresion
     */
    @JsonIgnore
    public Boolean getBindImpresion() {
        return indImpresion != null && indImpresion.intValue() == 1;
    }

    /**
     * @param bindImpresion
     *            the bindImpresion to set
     */
    @JsonIgnore
    public void setBindImpresion(Boolean bindImpresion) {
        this.indImpresion = Boolean.TRUE.equals(bindImpresion) ? 1 : 0;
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
     * @return the conceptos
     */
    public List<FacturaConceptoBIDTO> getConceptos() {
        return conceptos;
    }

    /**
     * @param conceptos
     *            the conceptos to set
     */
    public void setConceptos(List<FacturaConceptoBIDTO> conceptos) {
        this.conceptos = conceptos;
    }

    /**
     * @return the oldNumFactInterno
     */
    public Long getOldNumFactInterno() {
        return oldNumFactInterno;
    }

    /**
     * @param oldNumFactInterno
     *            the oldNumFactInterno to set
     */
    public void setOldNumFactInterno(Long oldNumFactInterno) {
        this.oldNumFactInterno = oldNumFactInterno;
    }

    /**
     * @return the simulacion
     */
    public Boolean getSimulacion() {
        return simulacion;
    }

    /**
     * @param simulacion
     *            the simulacion to set
     */
    public void setSimulacion(Boolean simulacion) {
        this.simulacion = simulacion;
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
     * @return the fecEnvio
     */
    public Date getFecEnvio() {
        return fecEnvio;
    }

    /**
     * @param fecEnvio
     *            the fecEnvio to set
     */
    public void setFecEnvio(Date fecEnvio) {
        this.fecEnvio = fecEnvio;
    }

    /**
     * @return the fecVencimientoHasta
     */
    public Date getFecVencimientoHasta() {
        return fecVencimientoHasta;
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

    /**
     * @param fecVencimientoHasta
     *            the fecVencimientoHasta to set
     */
    public void setFecVencimientoHasta(Date fecVencimientoHasta) {
        this.fecVencimientoHasta = fecVencimientoHasta;
    }

    /**
     * @return the mail
     */
    public String getMail() {
        return mail;
    }

    /**
     * @param mail
     *            the mail to set
     */
    public void setMail(String mail) {
        this.mail = mail;
    }

    /**
     * @return the indModificada
     */
    public Integer getIndModificada() {
        return indModificada;
    }

    public String getTxtFormapago() {
        return txtFormapago;
    }

    public void setTxtFormapago(String txtFormapago) {
        this.txtFormapago = txtFormapago;
    }

    /**
     * @param indModificada
     *            the indModificada to set
     */
    public void setIndModificada(Integer indModificada) {
        this.indModificada = indModificada;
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

    public ClienteCCDTO getClienteDTO() {
        return clienteDTO;
    }

    public void setClienteDTO(ClienteCCDTO clienteDTO) {
        this.clienteDTO = clienteDTO;
    }

    public String getNumFacturaRetificada() {
        return numFacturaRetificada;
    }

    public void setNumFacturaRetificada(String numFacturaRetificada) {
        this.numFacturaRetificada = numFacturaRetificada;
    }

    public Integer getIndLibroIva() {
        return indLibroIva;
    }

    public void setIndLibroIva(Integer indLibroIva) {
        this.indLibroIva = indLibroIva;
    }

    public Integer getModoFactura() {
        return modoFactura;
    }

    public void setModoFactura(Integer modoFactura) {
        this.modoFactura = modoFactura;
    }

    public NumSerieBIDTO getNumSerieBIDTO() {
        return numSerieBIDTO;
    }

    public void setNumSerieBIDTO(NumSerieBIDTO numSerieBIDTO) {
        this.numSerieBIDTO = numSerieBIDTO;
    }

    public Long getCodClienteFacturaGsParam() {
        return codClienteFacturaGsParam;
    }

    public void setCodClienteFacturaGsParam(Long codClienteFacturaGsParam) {
        this.codClienteFacturaGsParam = codClienteFacturaGsParam;
    }

    public Integer getB2BrouterInvoiceId() {
        return b2BrouterInvoiceId;
    }

    public void setB2BrouterInvoiceId(Integer b2BrouterInvoiceId) {
        this.b2BrouterInvoiceId = b2BrouterInvoiceId;
    }

    public Integer getCodCtaFacturacion() {
        return codCtaFacturacion;
    }

    public void setCodCtaFacturacion(Integer codCtaFacturacion) {
        this.codCtaFacturacion = codCtaFacturacion;
    }

}