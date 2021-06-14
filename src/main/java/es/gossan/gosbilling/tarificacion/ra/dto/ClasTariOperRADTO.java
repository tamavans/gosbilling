package es.gossan.gosbilling.tarificacion.ra.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class ClasTariOperRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1148756761017057640L;

    private ProductoGEDTO producto;
    private String codTarifa; // COD_TARIFA VARCHAR2(100 CHAR)
    // name --> DES_TARIFA VARCHAR2(100 CHAR)
    private Integer tipTarifa; // TIP_TARIFA NUMBER(1,0)

    public ClasTariOperRADTO() {
    }

    public ClasTariOperRADTO(String codTarifa) {
        this.codTarifa = codTarifa;
    }

    /**
     * @return the producto
     */
    public ProductoGEDTO getProducto() {
        return producto;
    }

    /**
     * @param producto
     *            the producto to set
     */
    public void setProducto(ProductoGEDTO producto) {
        this.producto = producto;
    }

    /**
     * @return the codTarifa
     */
    public String getCodTarifa() {
        return codTarifa;
    }

    /**
     * @param codTarifa
     *            the codTarifa to set
     */
    public void setCodTarifa(String codTarifa) {
        this.codTarifa = codTarifa;
    }

    /**
     * @return the tipTarifa
     */
    public Integer getTipTarifa() {
        return tipTarifa;
    }

    /**
     * @param tipTarifa
     *            the tipTarifa to set
     */
    public void setTipTarifa(Integer tipTarifa) {
        this.tipTarifa = tipTarifa;
    }

}