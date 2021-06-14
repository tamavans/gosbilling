package es.gossan.gosbilling.llamadas.ra.dto;

import es.gossan.core.dto.BasicDTO;

public class TipLlamadaRADTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 8552771850506895367L;

    /*
     * COD_TIPLLAMADA --> id
     * 
     * DES_TIPLLAMADA ---> name
     */

    public TipLlamadaRADTO() {
    }

    public TipLlamadaRADTO(Long id) {
        setId(id);
    }
}