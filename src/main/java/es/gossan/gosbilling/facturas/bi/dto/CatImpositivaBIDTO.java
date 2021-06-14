package es.gossan.gosbilling.facturas.bi.dto;

import es.gossan.core.dto.BasicDTO;

public class CatImpositivaBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7134557865172451647L;

    /**
     * COD_CATIMPOSITIVA --> id
     * 
     * TXT_CATIMPOSITIVA --> name
     */

    public CatImpositivaBIDTO() {
    }

    public CatImpositivaBIDTO(long id) {
        super.setId(id);
    }

}
