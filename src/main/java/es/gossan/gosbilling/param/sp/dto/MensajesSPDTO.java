package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class MensajesSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1322878177073283849L;

    /**
     * xdefecto
     */
    public MensajesSPDTO() {
        // TODO Auto-generated constructor stub
    }

    /**
     * mapeo mybatis
     * 
     * @param cod
     * @param name
     * @param order
     */
    public MensajesSPDTO(Long cod, String name) {
        setId(cod);
        setName(name);
    }

}
