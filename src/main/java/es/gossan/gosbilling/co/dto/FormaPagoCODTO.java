/**
 * 
 */
package es.gossan.gosbilling.co.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.dto.EmpresaBIDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class FormaPagoCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8362606034510272201L;

    /*
     * COD_FORMAPAGO --> id COD_FORMAPAGO NUMBER(10,0) codigo Formas de Pago
     * 
     * TXT_FORMAPAGO --> name TXT_FORMAPAGO VARCHAR2(255 BYTE) Literal de la forma de pago
     */
    private Integer codN19;// COD_N19 NUMBER(1,0) 0 no es n19, 1 si procedimiento primero, 2 procedimeinto segundo
    private String codCCCCobro; // COD_CCC_COBRO VARCHAR2(20 BYTE) --> CCC de cobro en N19
    private String indFiscal; // IND_FISCAL VARCHAR2(20 BYTE) --> Indicador fiscal para el cobro
    private String indSufijoEnvio;// IND_SUFIJO_ENVIO VARCHAR2(3 BYTE) --> Subfijo del envio
    private String txtPresentador; // TXT_PRESENTADOR VARCHAR2(40 BYTE) --> Nombre social del cobrador
    private String txtDescripcionDefecto; // TXT_DESCRIPCION_DEFECTO VARCHAR2(40 BYTE) ---> Descripcion por defecto de cargo en Forma1 obligatorio si
                                          // es pago bancario.
    private Integer codOficinaN19;// COD_OFICINA_N19 NUMBER(4,0) default 0
    private Integer codBancoN19; // COD_BANCO_N19 NUMBER(4,0) default 0
    private Integer indPagoCobrado; // IND_PAGO_COBRADO NUMBER(1,0) default 1
    private Boolean filtroN19;
    private Integer indPersona;
    private Integer limiteOperaciones;
    private String bic;

    private String txtPresentadorAlter;
    private String indFiscalAlter;
    private String indSufijoAlter;
    private Integer indPersonaAlter;

    private Integer indVisible;

    private String propositoPago;
    private Integer indFinanciacion;

    private Integer indTipo;

    private Integer indOrden;

    private String txtPermiso;

    private EmpresaBIDTO empresa;

    public FormaPagoCODTO() {
        empresa = new EmpresaBIDTO();
    }

    public FormaPagoCODTO(Long id) {
        this();
        super.setId(id);
    }

    /**
     * @return the codN19
     */
    public Integer getCodN19() {
        return codN19;
    }

    /**
     * @param codN19
     *            the codN19 to set
     */
    public void setCodN19(Integer codN19) {
        this.codN19 = codN19;
    }

    /**
     * @return the codCCCCobro
     */
    public String getCodCCCCobro() {
        return codCCCCobro;
    }

    /**
     * @param codCCCCobro
     *            the codCCCCobro to set
     */
    public void setCodCCCCobro(String codCCCCobro) {
        this.codCCCCobro = codCCCCobro;
    }

    /**
     * @return the indFiscal
     */
    public String getIndFiscal() {
        return indFiscal;
    }

    /**
     * @param indFiscal
     *            the indFiscal to set
     */
    public void setIndFiscal(String indFiscal) {
        this.indFiscal = indFiscal;
    }

    /**
     * @return the indSufijoEnvio
     */
    public String getIndSufijoEnvio() {
        return indSufijoEnvio;
    }

    /**
     * @param indSufijoEnvio
     *            the indSufijoEnvio to set
     */
    public void setIndSufijoEnvio(String indSufijoEnvio) {
        this.indSufijoEnvio = indSufijoEnvio;
    }

    /**
     * @return the txtPresentador
     */
    public String getTxtPresentador() {
        return txtPresentador;
    }

    /**
     * @param txtPresentador
     *            the txtPresentador to set
     */
    public void setTxtPresentador(String txtPresentador) {
        this.txtPresentador = txtPresentador;
    }

    /**
     * @return the txtDescripcionDefecto
     */
    public String getTxtDescripcionDefecto() {
        return txtDescripcionDefecto;
    }

    /**
     * @param txtDescripcionDefecto
     *            the txtDescripcionDefecto to set
     */
    public void setTxtDescripcionDefecto(String txtDescripcionDefecto) {
        this.txtDescripcionDefecto = txtDescripcionDefecto;
    }

    /**
     * @return the codOficinaN19
     */
    public Integer getCodOficinaN19() {
        return codOficinaN19;
    }

    /**
     * @param codOficinaN19
     *            the codOficinaN19 to set
     */
    public void setCodOficinaN19(Integer codOficinaN19) {
        this.codOficinaN19 = codOficinaN19;
    }

    /**
     * @return the codBancoN19
     */
    public Integer getCodBancoN19() {
        return codBancoN19;
    }

    /**
     * @param codBancoN19
     *            the codBancoN19 to set
     */
    public void setCodBancoN19(Integer codBancoN19) {
        this.codBancoN19 = codBancoN19;
    }

    /**
     * @return the indPagoCobrado
     */
    public Integer getIndPagoCobrado() {
        return indPagoCobrado;
    }

    /**
     * @param indPagoCobrado
     *            the indPagoCobrado to set
     */
    public void setIndPagoCobrado(Integer indPagoCobrado) {
        this.indPagoCobrado = indPagoCobrado;
    }

    public boolean isBindPagoCobrado() {
        return indPagoCobrado != null && indPagoCobrado == 1;
    }

    public void setBindPagoCobrado(boolean bIndPagoCobrado) {
        this.indPagoCobrado = bIndPagoCobrado ? 1 : 0;
    }

    /**
     * @return the filtroN19
     */
    public Boolean getFiltroN19() {
        return filtroN19;
    }

    /**
     * @param filtroN19
     *            the filtroN19 to set
     */
    public void setFiltroN19(Boolean filtroN19) {
        this.filtroN19 = filtroN19;
    }

    public Integer getIndPersona() {
        return indPersona;
    }

    public void setIndPersona(Integer indPersona) {
        this.indPersona = indPersona;
    }

    public Integer getLimiteOperaciones() {
        return limiteOperaciones;
    }

    public void setLimiteOperaciones(Integer limiteOperaciones) {
        this.limiteOperaciones = limiteOperaciones;
    }

    public String getBic() {
        return bic;
    }

    public void setBic(String bic) {
        this.bic = bic;
    }

    public String getTxtPresentadorAlter() {
        return txtPresentadorAlter;
    }

    public void setTxtPresentadorAlter(String txtPresentadorAlter) {
        this.txtPresentadorAlter = txtPresentadorAlter;
    }

    public String getIndFiscalAlter() {
        return indFiscalAlter;
    }

    public void setIndFiscalAlter(String indFiscalAlter) {
        this.indFiscalAlter = indFiscalAlter;
    }

    public Integer getIndPersonaAlter() {
        return indPersonaAlter;
    }

    public void setIndPersonaAlter(Integer indPersonaAlter) {
        this.indPersonaAlter = indPersonaAlter;
    }

    public Boolean getBindPersonaAlter() {
        return indPersonaAlter != null && indPersonaAlter.intValue() == 1;
    }

    public void setBindPersonaAlter(Boolean bindPersonaAlter) {
        this.indPersonaAlter = Boolean.TRUE.equals(bindPersonaAlter) ? 1 : 0;
    }

    public String getIndSufijoAlter() {
        return indSufijoAlter;
    }

    public void setIndSufijoAlter(String indSufijoAlter) {
        this.indSufijoAlter = indSufijoAlter;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

    public Boolean getBindVisible() {
        return indVisible != null && indVisible.intValue() == 1;
    }

    public void setBindVisible(Boolean bindVisible) {
        this.indVisible = Boolean.TRUE.equals(bindVisible) ? 1 : 0;
    }

    public FormaPagoCODTO setIndVisibleObject(Integer indVisible) {
        this.indVisible = indVisible;
        return this;
    }

    public String getPropositoPago() {
        return propositoPago;
    }

    public void setPropositoPago(String propositoPago) {
        this.propositoPago = propositoPago;
    }

    public Integer getFinanciacion() {
        return indFinanciacion;
    }

    public void setFinanciacion(Integer indFinanciacion) {
        this.indFinanciacion = indFinanciacion;
    }

    public Boolean getBindFinanciacion() {
        return indFinanciacion != null && indFinanciacion.intValue() == 1;
    }

    public void setBindFinanciacion(Boolean bindFinanciacion) {
        this.indFinanciacion = Boolean.TRUE.equals(bindFinanciacion) ? 1 : 0;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

    public Integer getIndOrden() {
        return indOrden;
    }

    public void setIndOrden(Integer indOrden) {
        this.indOrden = indOrden;
    }

    public EmpresaBIDTO getEmpresa() {
        return empresa;
    }

    public void setEmpresa(EmpresaBIDTO empresa) {
        this.empresa = empresa;
    }

    public String getTxtPermiso() {
        return txtPermiso;
    }

    public void setTxtPermiso(String txtPermiso) {
        this.txtPermiso = txtPermiso;
    }
}
