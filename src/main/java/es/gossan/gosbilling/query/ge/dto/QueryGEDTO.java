package es.gossan.gosbilling.query.ge.dto;

import es.gossan.core.dto.BasicDTO;

public class QueryGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3242630717610149721L;
    // id --> COD_QUERY NUMBER(10,0)
    // name --> TXT_NOMBRE VARCHAR2(200 BYTE)
    // description --> TXT_DESCRIPCION VARCHAR2(500 BYTE)
    private String txtField; // TXT_FIELD VARCHAR2(1000 BYTE)
    private String txtQuery; // TXT_QUERY VARCHAR2(2000 BYTE)
    private String txtParam; // TXT_PARAM VARCHAR2(1000 BYTE)
    private Long codOrden; // COD_ORDEN NUMBER(10,0) Yes Indica el orden de ejecución para el tipo =1.
    private Integer codClase; // COD_CLASE NUMBER(1,0) Yes Indica si es un insert=0, update=1, delete=2, select=3.
    // private Integer codTipo; // COD_TIPO NUMBER(3,0) Yes Indica el tipo de query, tipo = 1 PROCESO VERIFICACION FACTURACION, tipo= 2 AutoInformes
    private TipoQueryGEDTO tipo; // tipo de query
    private Long codProceso; // indentifica el proceso al que pertenece la query solo es valido si tipo es 1
    private String txtPermiso;

    private Boolean mostrarPV; // muestra registros del proceso de validación.
    private Boolean mostrarInfoSystem = null;

    public QueryGEDTO() {
    }

    /**
     * @return the txtField
     */
    public String getTxtField() {
        return txtField;
    }

    /**
     * @param txtField
     *            the txtField to set
     */
    public void setTxtField(String txtField) {
        this.txtField = txtField;
    }

    /**
     * @return the txtQuery
     */
    public String getTxtQuery() {
        return txtQuery;
    }

    /**
     * @param txtQuery
     *            the txtQuery to set
     */
    public void setTxtQuery(String txtQuery) {
        this.txtQuery = txtQuery;
    }

    /**
     * @return the codOrden
     */
    public Long getCodOrden() {
        return codOrden;
    }

    /**
     * @param codOrden
     *            the codOrden to set
     */
    public void setCodOrden(Long codOrden) {
        this.codOrden = codOrden;
    }

    /**
     * @return the codClase
     */
    public Integer getCodClase() {
        return codClase;
    }

    /**
     * @param codClase
     *            the codClase to set
     */
    public void setCodClase(Integer codClase) {
        this.codClase = codClase;
    }

    /**
     * @return the codProceso
     */
    public Long getCodProceso() {
        return codProceso;
    }

    /**
     * @param codProceso
     *            the codProceso to set
     */
    public void setCodProceso(Long codProceso) {
        this.codProceso = codProceso;
    }

    /**
     * @return the txtParam
     */
    public String getTxtParam() {
        return txtParam;
    }

    /**
     * @param txtParam
     *            the txtParam to set
     */
    public void setTxtParam(String txtParam) {
        this.txtParam = txtParam;
    }

    /**
     * @return the tipo
     */
    public TipoQueryGEDTO getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(TipoQueryGEDTO tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the mostrarPV
     */
    public Boolean getMostrarPV() {
        return mostrarPV;
    }

    /**
     * @param mostrarPV
     *            the mostrarPV to set
     */
    public void setMostrarPV(Boolean mostrarPV) {
        this.mostrarPV = mostrarPV;
    }

    public Boolean getMostrarInfoSystem() {
        return mostrarInfoSystem;
    }

    public void setMostrarInfoSystem(Boolean mostrarInfoSystem) {
        this.mostrarInfoSystem = mostrarInfoSystem;
    }

    public String getTxtPermiso() {
        return txtPermiso;
    }

    public void setTxtPermiso(String txtPermiso) {
        this.txtPermiso = txtPermiso;
    }

}