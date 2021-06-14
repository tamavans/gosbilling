package es.gossan.gosbilling.cajas.co.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class OperacionesCajaCODTO extends BasicDTO {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -2591117236008892414L;

    // id --> COD_OPERACION_CAJA NUMBER(15,0)
    private CabecerasCajaCODTO cabecera; // COD_CABECERA_CAJA NUMBER(15,0)
    private ConceptosCajaCODTO concepto; // COD_CONCEPTO NUMBER(10,0)
    private String txtUsuario; // TXT_USUARIO VARCHAR2(50 BYTE)
    private Integer indOperacion; // IND_OPERACION NUMBER(1,0) || indicador de operacion 1= Entrada en caja, 0 salida de la caja
    // descripcion --> TXT_DESCRIPCION VARCHAR2(500 BYTE)
    private Date fecOperacion; // FEC_OPERACION DATE
    private Double impOperacion; // IMP_OPERACION NUMBER(15,5)
    private Long codIntroCartera;
    private int tipo; // indica el tipo de operacion 0 = Operacion de CO_OPERACIONES_CAJA, 1 pago manual...
    private String numFactura;

    public OperacionesCajaCODTO() {
        tipo = 0;
    }

    /**
     * @return the cabecera
     */
    public CabecerasCajaCODTO getCabecera() {
        return cabecera;
    }

    /**
     * @param cabecera
     *            the cabecera to set
     */
    public void setCabecera(CabecerasCajaCODTO cabecera) {
        this.cabecera = cabecera;
    }

    /**
     * @return the concepto
     */
    public ConceptosCajaCODTO getConcepto() {
        return concepto;
    }

    /**
     * @param concepto
     *            the concepto to set
     */
    public void setConcepto(ConceptosCajaCODTO concepto) {
        this.concepto = concepto;
    }

    /**
     * @return the txtUsuario
     */
    public String getTxtUsuario() {
        return txtUsuario;
    }

    /**
     * @param txtUsuario
     *            the txtUsuario to set
     */
    public void setTxtUsuario(String txtUsuario) {
        this.txtUsuario = txtUsuario;
    }

    /**
     * @return the indOperacion
     */
    public Integer getIndOperacion() {
        return indOperacion;
    }

    /**
     * @param indOperacion
     *            the indOperacion to set
     */
    public void setIndOperacion(Integer indOperacion) {
        this.indOperacion = indOperacion;
    }

    /**
     * @return the fecOperacion
     */
    public Date getFecOperacion() {
        return fecOperacion;
    }

    /**
     * @param fecOperacion
     *            the fecOperacion to set
     */
    public void setFecOperacion(Date fecOperacion) {
        this.fecOperacion = fecOperacion;
    }

    /**
     * @return the impOperacion
     */
    public Double getImpOperacion() {
        return impOperacion;
    }

    /**
     * @param impOperacion
     *            the impOperacion to set
     */
    public void setImpOperacion(Double impOperacion) {
        this.impOperacion = impOperacion;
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
     * @return the tipo
     */
    public int getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(int tipo) {
        this.tipo = tipo;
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

}