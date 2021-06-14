package es.gossan.gosbilling.param.re.dto;

import es.gossan.core.dto.BasicDTO;

public class TipoInformeREDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5004339352868211206L;

    public TipoInformeREDTO() {
    }

    public TipoInformeREDTO(Long id, String name) {
        setId(id);
        setName(name);
    }
}
