package es.gossan.gosbilling.tarificacion.ra.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class FracSegundoRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2254725609377651820L;

    private ProductoGEDTO producto; // COD_PRODUCTO NUMBER(10,0)

    // id --> COD_SEGUNDO NUMBER(3,0)
    // name --> DES_FRACCION VARCHAR2(35 CHAR)

    public FracSegundoRADTO() {
        this(null, null);
    }

    public FracSegundoRADTO(Long id, String name) {
        super.setId(id);
        super.setName(name);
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

}