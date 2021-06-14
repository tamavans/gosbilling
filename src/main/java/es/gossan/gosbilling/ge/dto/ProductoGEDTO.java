package es.gossan.gosbilling.ge.dto;

import es.gossan.core.dto.BasicDTO;

public class ProductoGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 559207729011646960L;

    /**
     * COD_PRODUCTO --> id
     * 
     * DES_PRODUCTO --> name
     */

    public ProductoGEDTO() {
    }

    public ProductoGEDTO(Long id) {
        this(id, null);
    }

    public ProductoGEDTO(Long id, String name) {
        super.setId(id);
        super.setName(name);
    }
}