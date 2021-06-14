package es.gossan.gosbilling.incidencias.sp.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class PDARertornoSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6182237918099913612L;

    private Long codTecnico; // COD_TECNICO NUMBER(10,0)
    private Long codIncidencia; // COD_INCIDENCIA NUMBER(10,0)
    private String txtDescripcion; // TXT_DESCRIPCION VARCHAR2(255 BYTE)
    private Long numUnidades; // NUM_UNIDADES NUMBER(10,0)
    private Double impPrecio; // IMP_PRECIO NUMBER(15,5)
    private Date fecha; // FECHA DATE
    private Date fecControl; // FEC_CONTROL DATE
    private Long codCoste; // COD_COSTE NUMBER(10,0)
    private Long codArticulo; // COD_ARTICULO NUMBER(10,0)
    private Long codSeq; // COD_SEQ NUMBER(10,0)

    public PDARertornoSPDTO() {
    }

    /**
     * @return the codTecnico
     */
    public Long getCodTecnico() {
        return codTecnico;
    }

    /**
     * @param codTecnico
     *            the codTecnico to set
     */
    public void setCodTecnico(Long codTecnico) {
        this.codTecnico = codTecnico;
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
     * @return the txtDescripcion
     */
    public String getTxtDescripcion() {
        return txtDescripcion;
    }

    /**
     * @param txtDescripcion
     *            the txtDescripcion to set
     */
    public void setTxtDescripcion(String txtDescripcion) {
        this.txtDescripcion = txtDescripcion;
    }

    /**
     * @return the numUnidades
     */
    public Long getNumUnidades() {
        return numUnidades;
    }

    /**
     * @param numUnidades
     *            the numUnidades to set
     */
    public void setNumUnidades(Long numUnidades) {
        this.numUnidades = numUnidades;
    }

    /**
     * @return the impPrecio
     */
    public Double getImpPrecio() {
        return impPrecio;
    }

    /**
     * @param impPrecio
     *            the impPrecio to set
     */
    public void setImpPrecio(Double impPrecio) {
        this.impPrecio = impPrecio;
    }

    /**
     * @return the fecha
     */
    public Date getFecha() {
        return fecha;
    }

    /**
     * @param fecha
     *            the fecha to set
     */
    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    /**
     * @return the fecControl
     */
    public Date getFecControl() {
        return fecControl;
    }

    /**
     * @param fecControl
     *            the fecControl to set
     */
    public void setFecControl(Date fecControl) {
        this.fecControl = fecControl;
    }

    /**
     * @return the codCoste
     */
    public Long getCodCoste() {
        return codCoste;
    }

    /**
     * @param codCoste
     *            the codCoste to set
     */
    public void setCodCoste(Long codCoste) {
        this.codCoste = codCoste;
    }

    /**
     * @return the codArticulo
     */
    public Long getCodArticulo() {
        return codArticulo;
    }

    /**
     * @param codArticulo
     *            the codArticulo to set
     */
    public void setCodArticulo(Long codArticulo) {
        this.codArticulo = codArticulo;
    }

    /**
     * @return the codSeq
     */
    public Long getCodSeq() {
        return codSeq;
    }

    /**
     * @param codSeq
     *            the codSeq to set
     */
    public void setCodSeq(Long codSeq) {
        this.codSeq = codSeq;
    }

}