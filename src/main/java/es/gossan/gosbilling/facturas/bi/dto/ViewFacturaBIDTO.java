package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;
import java.util.GregorianCalendar;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;

public class ViewFacturaBIDTO extends BasicDTO {

    /**
     * serial UID
     */
    private static final long serialVersionUID = -8339420334211020854L;

    private Long numFactinterno;
    private String numFactura;
    private Long tipDocum;
    private Integer tipProceso;
    private Long codCentroEmisor;
    private Long codCliente;
    private Date fecEmision;
    private Long numDiasVencimiento;
    private Date fecVencimiento;
    private Long codPeriodo;
    private Date fecInidatcobros;
    private Double totFactura;
    private Double totNeto;
    private Double totPagar;
    private Double acumDescuento;
    private Double acumIva;
    private Long numFactref;
    private String nomUsuarora;
    // ind_pasocobros = 0 NO esta en cobros
    // ind_pasocobros = 1 esta en cobros
    // ind_pasocobros = 2 esta en cobros, es un abono que ha encontrado la factura y se pasa automáticamente
    private Integer indPacobros;
    private Integer indPacontable;
    private Integer indImpresion;
    private Date fecDesdef;
    private Date fecHastaf;
    private String txtIndfiscal;
    private String txtNombre;
    private String txtApellido;
    private String txtLastApellido;
    private String txtCalle;
    private Long codLocalidad;
    private String txtLocalidad;
    private Long codProvincia;
    private String txtProvincia;
    private Long codPais;
    private String txtPais;
    private String codPostal;
    private Long indFormapago;
    private String nombreIndFormarPago;
    private String txtNumformatopago;
    private String txtObsFactura;
    private Long codGrpimpresion;
    private Long codCdescuento;
    private Long codCatimpositiva;
    private String nombreCategoriaImpositiva;
    private Long indTitularPago;
    private String txtFicheroConta;
    private Integer tipoFactura;
    private Double importeEnCartera; // Indica el importe de la factura en cartera
    private Integer indM340;

    private Integer max; // devuelve un numero máximo de resultados si esta informado. max > ROWNUM

    public ViewFacturaBIDTO() {
    }

    public ViewFacturaBIDTO(Long id) {
        super();
        setId(id);
    }

    public ViewFacturaBIDTO setCodClienteObject(Long codCliente) {
        this.codCliente = codCliente;
        return this;
    }

    /**
     * Devuelve el nombre de la factura para el componente ultimas facturas.
     * 
     * @return
     */
    public String getNombreFactura() {
        String nombre = "";
        if (!StringUtils.isBlank(numFactura)) {
            nombre = numFactura;
        }

        if (fecEmision != null) {
            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(fecEmision);
            if (!StringUtils.isBlank(nombre)) {
                nombre += " - ";
            }
            nombre += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + String.valueOf(gc.get(GregorianCalendar.MONTH)));
        }
        return nombre;
    }

    public String getSinpleTag() {
        if (tipDocum != null) {
            TipoDocumentoEnum t = TipoDocumentoEnum.inverse(tipDocum);
            if (t != null) {
                return String.valueOf(t.getAcronimo());
            }
        }
        return "";
    }

    /**
     * @return the numFactinterno
     */
    public Long getNumFactinterno() {
        return numFactinterno;
    }

    /**
     * @param numFactinterno
     *            the numFactinterno to set
     */
    public void setNumFactinterno(Long numFactinterno) {
        this.numFactinterno = numFactinterno;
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
     * @return the codLocalidad
     */
    public Long getCodLocalidad() {
        return codLocalidad;
    }

    /**
     * @param codLocalidad
     *            the codLocalidad to set
     */
    public void setCodLocalidad(Long codLocalidad) {
        this.codLocalidad = codLocalidad;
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
     * @return the codProvincia
     */
    public Long getCodProvincia() {
        return codProvincia;
    }

    /**
     * @param codProvincia
     *            the codProvincia to set
     */
    public void setCodProvincia(Long codProvincia) {
        this.codProvincia = codProvincia;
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
     * @return the codPais
     */
    public Long getCodPais() {
        return codPais;
    }

    /**
     * @param codPais
     *            the codPais to set
     */
    public void setCodPais(Long codPais) {
        this.codPais = codPais;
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
     * @return the codCatimpositiva
     */
    public Long getCodCatimpositiva() {
        return codCatimpositiva;
    }

    /**
     * @param codCatimpositiva
     *            the codCatimpositiva to set
     */
    public void setCodCatimpositiva(Long codCatimpositiva) {
        this.codCatimpositiva = codCatimpositiva;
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
     * @return the tipoFactura
     */
    public Integer getTipoFactura() {
        return tipoFactura;
    }

    /**
     * @param tipoFactura
     *            the tipoFactura to set
     */
    public void setTipoFactura(Integer tipoFactura) {
        this.tipoFactura = tipoFactura;
    }

    /**
     * @return the nombreIndFormarPago
     */
    public String getNombreIndFormarPago() {
        return nombreIndFormarPago;
    }

    /**
     * @param nombreIndFormarPago
     *            the nombreIndFormarPago to set
     */
    public void setNombreIndFormarPago(String nombreIndFormarPago) {
        this.nombreIndFormarPago = nombreIndFormarPago;
    }

    /**
     * @return the nombreCategoriaImpositiva
     */
    public String getNombreCategoriaImpositiva() {
        return nombreCategoriaImpositiva;
    }

    /**
     * @param nombreCategoriaImpositiva
     *            the nombreCategoriaImpositiva to set
     */
    public void setNombreCategoriaImpositiva(String nombreCategoriaImpositiva) {
        this.nombreCategoriaImpositiva = nombreCategoriaImpositiva;
    }

    /**
     * @return the numDiasVencimiento
     */
    public Long getNumDiasVencimiento() {
        return numDiasVencimiento;
    }

    /**
     * @param numDiasVencimiento
     *            the numDiasVencimiento to set
     */
    public void setNumDiasVencimiento(Long numDiasVencimiento) {
        this.numDiasVencimiento = numDiasVencimiento;
    }

    /**
     * @return the max
     */
    public Integer getMax() {
        return max;
    }

    /**
     * @param max
     *            the max to set
     */
    public void setMax(Integer max) {
        this.max = max;
    }

    public Integer getIndM340() {
        return indM340;
    }

    public void setIndM340(Integer indM340) {
        this.indM340 = indM340;
    }

    public Double getImporteEnCartera() {
        return importeEnCartera;
    }

    public void setImporteEnCartera(Double importeEnCartera) {
        this.importeEnCartera = importeEnCartera;
    }

}