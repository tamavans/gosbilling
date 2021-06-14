package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;

public class RegCuadranteDescuentoMKDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 7442660782907278609L;

    private CuadrantesDescuentoMKDTO cuadrante;
    private Long codLinea;
    private Double impDescuento;// NUMBER(14,4)
    private String indTipoDescuento;
    private Double numDesde;// NUMBER(14,4)
    private Double numHasta; // NUMBER(14,4)

    public RegCuadranteDescuentoMKDTO() {
    }

    /**
     * @return the cuadrante
     */
    public CuadrantesDescuentoMKDTO getCuadrante() {
        return cuadrante;
    }

    /**
     * @param cuadrante
     *            the cuadrante to set
     */
    public void setCuadrante(CuadrantesDescuentoMKDTO cuadrante) {
        this.cuadrante = cuadrante;
    }

    /**
     * @return the codLinea
     */
    public Long getCodLinea() {
        return codLinea;
    }

    /**
     * @param codLinea
     *            the codLinea to set
     */
    public void setCodLinea(Long codLinea) {
        this.codLinea = codLinea;
    }

    /**
     * @return the impDescuento
     */
    public Double getImpDescuento() {
        return impDescuento;
    }

    /**
     * @param impDescuento
     *            the impDescuento to set
     */
    public void setImpDescuento(Double impDescuento) {
        this.impDescuento = impDescuento;
    }

    /**
     * @return the indTipoDescuento
     */
    public String getIndTipoDescuento() {
        return indTipoDescuento;
    }

    /**
     * @param indTipoDescuento
     *            the indTipoDescuento to set
     */
    public void setIndTipoDescuento(String indTipoDescuento) {
        this.indTipoDescuento = indTipoDescuento;
    }

    /**
     * @return the numDesde
     */
    public Double getNumDesde() {
        return numDesde;
    }

    /**
     * @param numDesde
     *            the numDesde to set
     */
    public void setNumDesde(Double numDesde) {
        this.numDesde = numDesde;
    }

    /**
     * @return the numHasta
     */
    public Double getNumHasta() {
        return numHasta;
    }

    /**
     * @param numHasta
     *            the numHasta to set
     */
    public void setNumHasta(Double numHasta) {
        this.numHasta = numHasta;
    }

}