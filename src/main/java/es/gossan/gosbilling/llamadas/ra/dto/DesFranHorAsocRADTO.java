package es.gossan.gosbilling.llamadas.ra.dto;

import es.gossan.core.dto.BasicDTO;

public class DesFranHorAsocRADTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5050669033982406801L;

    private Long codProducto;

    // COD_FRANHORASOC --> id
    // DES_FRANHORASOC --> super.name

    public DesFranHorAsocRADTO() {
    }

    /**
     * @return the codProducto
     */
    public Long getCodProducto() {
        return codProducto;
    }

    /**
     * @param codProducto
     *            the codProducto to set
     */
    public void setCodProducto(Long codProducto) {
        this.codProducto = codProducto;
    }

}