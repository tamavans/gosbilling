package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.ge.dto.TipoImpresionGEDTO;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;

public class ClientesBIDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -5178077797420359416L;

    private Date fecDesde;
    private Date fecHasta;
    private Date fecBaja;
    private CatImpositivaBIDTO catImpositiva; // codCatimpositiva;
    private AgrupacionesMKDTO agrupacion; // codCdescuento;
    private Long numDiasvenc;
    private NumSerieBIDTO numSerie;
    private Long codPeriodo;
    private Long codClienteP;
    // private Long codCliente; --> id
    private Long numContadorDesc;
    private Long numContadorOrig;
    private Long numCiclosAplicarServicio;
    private Long indFacturado;
    private Long codTipcliente;
    private CiclosBIDTO ciclo; // private Long codCiclo;
    private GRPImpresionDTO grpImpresion; // private Long codGrpimpresion;
    private LocalidadGEDTO localidad; // private Long codLocalidad; private Long codProvincia; private Long codPais;
    private CATClienteDTO catCliente; // private Long codCatcliente;
    private Integer indFacturable;
    private FormaPagoCODTO formapago;// indFormapago;
    private TipoImpresionGEDTO tipoImpresion;// indImpresion; // tipo Impresion
    private Integer indAlta;
    private Integer indActuacion;
    private String txtIndfiscal;
    private String txtApellido;
    private String txtNombre;
    private String txtLastApellido;
    private String codPostal;
    private String txtCalle;
    private String txtNumformatopago;

    private Boolean bloqueado; // solo para interfaz de cliente;

    public ClientesBIDTO() {
    }

    public ClientesBIDTO(Long codCliente) {
        this.setId(codCliente);
    }

    /**
     * @return the fecDesde
     */
    public Date getFecDesde() {
        return fecDesde;
    }

    /**
     * @param fecDesde
     *            the fecDesde to set
     */
    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the numDiasvenc
     */
    public Long getNumDiasvenc() {
        return numDiasvenc;
    }

    /**
     * @param numDiasvenc
     *            the numDiasvenc to set
     */
    public void setNumDiasvenc(Long numDiasvenc) {
        this.numDiasvenc = numDiasvenc;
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
    public ClientesBIDTO setCodPeriodoObject(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
        return this;
    }

    /**
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    /**
     * @return the codClienteP
     */
    public Long getCodClienteP() {
        return codClienteP;
    }

    /**
     * @param codClienteP
     *            the codClienteP to set
     */
    public void setCodClienteP(Long codClienteP) {
        this.codClienteP = codClienteP;
    }

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return getId();
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        this.setId(codCliente);
    }

    /**
     * @return the numContadorDesc
     */
    public Long getNumContadorDesc() {
        return numContadorDesc;
    }

    /**
     * @param numContadorDesc
     *            the numContadorDesc to set
     */
    public void setNumContadorDesc(Long numContadorDesc) {
        this.numContadorDesc = numContadorDesc;
    }

    /**
     * @return the numContadorOrig
     */
    public Long getNumContadorOrig() {
        return numContadorOrig;
    }

    /**
     * @param numContadorOrig
     *            the numContadorOrig to set
     */
    public void setNumContadorOrig(Long numContadorOrig) {
        this.numContadorOrig = numContadorOrig;
    }

    /**
     * @return the numCiclosAplicarServicio
     */
    public Long getNumCiclosAplicarServicio() {
        return numCiclosAplicarServicio;
    }

    /**
     * @param numCiclosAplicarServicio
     *            the numCiclosAplicarServicio to set
     */
    public void setNumCiclosAplicarServicio(Long numCiclosAplicarServicio) {
        this.numCiclosAplicarServicio = numCiclosAplicarServicio;
    }

    /**
     * @return the indFacturado
     */
    public Long getIndFacturado() {
        return indFacturado;
    }

    /**
     * @param indFacturado
     *            the indFacturado to set
     */
    public void setIndFacturado(Long indFacturado) {
        this.indFacturado = indFacturado;
    }

    /**
     * @return the codTipcliente
     */
    public Long getCodTipcliente() {
        return codTipcliente;
    }

    /**
     * @param codTipcliente
     *            the codTipcliente to set
     */
    public void setCodTipcliente(Long codTipcliente) {
        this.codTipcliente = codTipcliente;
    }

    /**
     * @return the ciclo
     */
    public CiclosBIDTO getCiclo() {
        return ciclo;
    }

    /**
     * @param ciclo
     *            the ciclo to set
     */
    public void setCiclo(CiclosBIDTO ciclo) {
        this.ciclo = ciclo;
    }

    /**
     * @return the grpImpresion
     */
    public GRPImpresionDTO getGrpImpresion() {
        return grpImpresion;
    }

    /**
     * @param grpImpresion
     *            the grpImpresion to set
     */
    public void setGrpImpresion(GRPImpresionDTO grpImpresion) {
        this.grpImpresion = grpImpresion;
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
     * @return the catCliente
     */
    public CATClienteDTO getCatCliente() {
        return catCliente;
    }

    /**
     * @param catCliente
     *            the catCliente to set
     */
    public void setCatCliente(CATClienteDTO catCliente) {
        this.catCliente = catCliente;
    }

    /**
     * @return the indFacturable
     */
    public Integer getIndFacturable() {
        return indFacturable;
    }

    /**
     * @param indFacturable
     *            the indFacturable to set
     */
    public void setIndFacturable(Integer indFacturable) {
        this.indFacturable = indFacturable;
    }

    /**
     * @return the indAlta
     */
    public Integer getIndAlta() {
        return indAlta;
    }

    /**
     * @param indAlta
     *            the indAlta to set
     */
    public void setIndAlta(Integer indAlta) {
        this.indAlta = indAlta;
    }

    /**
     * @return the indActuacion
     */
    public Integer getIndActuacion() {
        return indActuacion;
    }

    /**
     * @param indActuacion
     *            the indActuacion to set
     */
    public void setIndActuacion(Integer indActuacion) {
        this.indActuacion = indActuacion;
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
     * @return the agrupacion
     */
    public AgrupacionesMKDTO getAgrupacion() {
        return agrupacion;
    }

    /**
     * @param agrupacion
     *            the agrupacion to set
     */
    public void setAgrupacion(AgrupacionesMKDTO agrupacion) {
        this.agrupacion = agrupacion;
    }

    /**
     * @return the formapago
     */
    public FormaPagoCODTO getFormapago() {
        return formapago;
    }

    /**
     * @param formapago
     *            the formapago to set
     */
    public void setFormapago(FormaPagoCODTO formapago) {
        this.formapago = formapago;
    }

    /**
     * @return the tipoImpresion
     */
    public TipoImpresionGEDTO getTipoImpresion() {
        return tipoImpresion;
    }

    /**
     * @param tipoImpresion
     *            the tipoImpresion to set
     */
    public void setTipoImpresion(TipoImpresionGEDTO tipoImpresion) {
        this.tipoImpresion = tipoImpresion;
    }

    /**
     * @return the bloqueado
     */
    public Boolean getBloqueado() {
        return bloqueado;
    }

    /**
     * @param bloqueado
     *            the bloqueado to set
     */
    public void setBloqueado(Boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    /**
     * @return the fecBaja
     */
    public Date getFecBaja() {
        return fecBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    public NumSerieBIDTO getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(NumSerieBIDTO numSerie) {
        this.numSerie = numSerie;
    }

}